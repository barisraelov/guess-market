package guessmarket.engine.importing;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.EventKindDTO;
import guessmarket.engine.exception.CommissionOutOfRangeException;
import guessmarket.engine.exception.DuplicateEventNameException;
import guessmarket.engine.exception.EventImportException;
import guessmarket.engine.exception.InvalidEventDataException;
import guessmarket.engine.exception.InvalidOptionsException;
import guessmarket.engine.exception.InvalidOrderBookDataException;
import guessmarket.engine.exception.XmlParseException;
import guessmarket.engine.generated.ex3.Commission;
import guessmarket.engine.generated.ex3.GMEvent;
import guessmarket.engine.generated.ex3.GMLMSR;
import guessmarket.engine.generated.ex3.GMMethod;
import guessmarket.engine.generated.ex3.GMOptions;
import guessmarket.engine.generated.ex3.GMOrderBook;
import guessmarket.engine.generated.ex3.GuessMarket;
import guessmarket.engine.importing.PreparedEventImportDTO.PreparedImportedEvent;
import guessmarket.engine.model.CommissionType;
import guessmarket.engine.model.Names;
import guessmarket.engine.money.Cents;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
import javax.xml.transform.sax.SAXSource;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses an EX3 events XML document from memory: XSD, XXE/DTD block, JAXB, business checks.
 *
 * <p>The original {@code byte[]} is never stored. No {@code File} or {@code Path} is created
 * for the payload.</p>
 */
public final class Ex3EventImporter {

    static final String SOURCE = "uploaded XML";

    private static final int MIN_COMMISSION = 0;
    private static final int MAX_COMMISSION = 90;
    private static final int REQUIRED_OPTION_COUNT = 2;

    private static final JAXBContext JAXB;
    private static final Schema SCHEMA;

    static {
        try {
            JAXB = JAXBContext.newInstance(GuessMarket.class);
            SCHEMA = loadSchema();
        } catch (JAXBException | SAXException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Ex3EventImporter() {
    }

    public static PreparedEventImportDTO prepare(byte[] xml) {
        if (xml == null || xml.length == 0) {
            throw new EventImportException("no XML was supplied");
        }
        GuessMarket parsed = unmarshal(xml);
        return toPrepared(parsed);
    }

    /**
     * Turns prepared data into new model objects. Does not attach them to a system, so a
     * failure here cannot consume event ids or create participations.
     */
    public static List<guessmarket.engine.model.GuessEvent> materialize(PreparedEventImportDTO prepared,
                                                                        int firstId) {
        if (prepared == null || prepared.getEvents().isEmpty()) {
            throw new EventImportException("no prepared events to import");
        }
        List<guessmarket.engine.model.GuessEvent> events = new ArrayList<>();
        int id = firstId;
        for (PreparedImportedEvent spec : prepared.getEvents()) {
            events.add(ImportedEventFactory.build(id, spec));
            id = Math.addExact(id, 1);
        }
        return events;
    }

    private static GuessMarket unmarshal(byte[] xml) {
        try {
            SAXParserFactory parserFactory = SAXParserFactory.newInstance();
            parserFactory.setNamespaceAware(true);
            parserFactory.setValidating(false);
            parserFactory.setXIncludeAware(false);
            parserFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            parserFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            parserFactory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            parserFactory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            parserFactory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
            XMLReader reader = parserFactory.newSAXParser().getXMLReader();
            reader.setEntityResolver((publicId, systemId) -> {
                throw new SAXException("external entities are not allowed");
            });
            Unmarshaller unmarshaller = JAXB.createUnmarshaller();
            unmarshaller.setSchema(SCHEMA);
            SAXSource source = new SAXSource(reader, new InputSource(new ByteArrayInputStream(xml)));
            Object result = unmarshaller.unmarshal(source);
            if (!(result instanceof GuessMarket market)) {
                throw new XmlParseException(SOURCE, "its root element is not Guess-Market", null);
            }
            return market;
        } catch (EventImportException e) {
            throw e;
        } catch (XmlParseException e) {
            throw e;
        } catch (JAXBException | SAXException | ParserConfigurationException e) {
            throw new XmlParseException(SOURCE, describe(e), e);
        }
    }

    private static Schema loadSchema() throws SAXException {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        InputStream stream = Ex3EventImporter.class.getResourceAsStream("GM-EX3-Schema.xsd");
        if (stream == null) {
            throw new SAXException("EX3 schema resource is missing from the engine classpath");
        }
        try (stream) {
            return factory.newSchema(new StreamSource(stream));
        } catch (java.io.IOException e) {
            throw new SAXException("EX3 schema resource could not be read", e);
        }
    }

    private static PreparedEventImportDTO toPrepared(GuessMarket parsed) {
        if (parsed.getGMEvents() == null || parsed.getGMEvents().getGMEvent() == null
                || parsed.getGMEvents().getGMEvent().isEmpty()) {
            throw new InvalidEventDataException(SOURCE, "it does not define even a single event");
        }
        List<GMEvent> rawEvents = parsed.getGMEvents().getGMEvent();
        Map<String, String> namesByKey = new LinkedHashMap<>();
        List<PreparedImportedEvent> prepared = new ArrayList<>();
        for (int i = 0; i < rawEvents.size(); i++) {
            int ordinal = i + 1;
            PreparedImportedEvent event = validateAndCopy(rawEvents.get(i), ordinal);
            String key = Names.key(event.getName());
            String previousInFile = namesByKey.put(key, event.getName());
            if (previousInFile != null) {
                throw new DuplicateEventNameException(previousInFile, event.getName());
            }
            prepared.add(event);
        }
        return new PreparedEventImportDTO(prepared);
    }

    private static PreparedImportedEvent validateAndCopy(GMEvent raw, int ordinal) {
        String name = trim(raw.getName());
        String nameForMessages = name.isEmpty() ? "<unnamed>" : name;
        if (name.isEmpty()) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages, "its name is empty");
        }

        Commission commission = raw.getCommission();
        if (commission == null) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages, "it has no commission element");
        }
        int percent = commission.getValue();
        if (percent < MIN_COMMISSION || percent > MAX_COMMISSION) {
            throw new CommissionOutOfRangeException(SOURCE, ordinal, nameForMessages, percent);
        }
        CommissionType commissionType = CommissionType.fromXmlValue(commission.getType());
        if (commissionType == null) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages,
                    "its commission type \"" + trim(commission.getType())
                            + "\" is not recognised - it must be either on-purchase or on-close");
        }

        GMOptions options = raw.getGMOptions();
        if (options == null || options.getGMOption() == null) {
            throw new InvalidOptionsException(SOURCE, ordinal, nameForMessages, "no options are defined");
        }
        List<String> optionNames = options.getGMOption();
        if (optionNames.size() != REQUIRED_OPTION_COUNT) {
            throw new InvalidOptionsException(SOURCE, ordinal, nameForMessages,
                    "it defines " + optionNames.size() + " option(s)");
        }
        String optionOne = trim(optionNames.get(0));
        String optionTwo = trim(optionNames.get(1));
        if (optionOne.isEmpty() || optionTwo.isEmpty()) {
            throw new InvalidOptionsException(SOURCE, ordinal, nameForMessages, "one of the option names is empty");
        }
        if (Names.key(optionOne).equals(Names.key(optionTwo))) {
            throw new InvalidOptionsException(SOURCE, ordinal, nameForMessages,
                    "both options are called \"" + optionOne + "\", so they cannot be told apart");
        }

        GMMethod method = raw.getGMMethod();
        if (method == null) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages, "it defines no trading method");
        }
        GMLMSR lmsr = method.getGMLMSR();
        GMOrderBook orderBook = method.getGMOrderBook();
        if (lmsr == null && orderBook == null) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages,
                    "it defines neither an LMSR section nor an order-book section");
        }
        if (lmsr != null && orderBook != null) {
            throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages,
                    "it defines both an LMSR section and an order-book section");
        }

        String description = trim(raw.getDescription());
        if (lmsr != null) {
            int b = lmsr.getB();
            if (b <= 0) {
                throw new InvalidEventDataException(SOURCE, ordinal, nameForMessages,
                        "its liquidity value b is " + b + ", but it must be a positive whole number");
            }
            return new PreparedImportedEvent(name, description, percent, commissionType.toDTO(),
                    optionOne, optionTwo, EventKindDTO.LMSR, b, 0, 0, false);
        }

        int initial = orderBook.getInitial();
        int d = orderBook.getD();
        if (initial < 0) {
            throw new InvalidOrderBookDataException(SOURCE, ordinal, nameForMessages,
                    "its initial investment is " + initial
                            + ", but it must be zero or a positive whole number");
        }
        if (d <= 0) {
            throw new InvalidOrderBookDataException(SOURCE, ordinal, nameForMessages,
                    "its base value d is " + d + ", but it must be a positive whole number");
        }
        try {
            Cents.fromWholeUnits(initial);
            Cents.fromWholeUnits(d);
        } catch (ArithmeticException ex) {
            throw new EventImportException(
                    "Event " + ordinal + " (\"" + nameForMessages
                            + "\") has an order-book amount that overflows when converted to cents.", ex);
        }
        boolean mintingAllowed = AllowMint.parse(orderBook.getAllowMint());
        return new PreparedImportedEvent(name, description, percent, commissionType.toDTO(),
                optionOne, optionTwo, EventKindDTO.ORDER_BOOK, 0, initial, d, mintingAllowed);
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    private static String describe(Exception e) {
        Throwable deepest = e;
        while (deepest.getCause() != null) {
            deepest = deepest.getCause();
        }
        String message = deepest.getMessage();
        return message == null || message.isEmpty() ? deepest.getClass().getSimpleName() : message;
    }
}
