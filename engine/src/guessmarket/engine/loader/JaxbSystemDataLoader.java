package guessmarket.engine.loader;

import guessmarket.engine.exception.InvalidFileExtensionException;
import guessmarket.engine.exception.XmlFileNotFoundException;
import guessmarket.engine.exception.XmlParseException;
import guessmarket.engine.generated.GMEvent;
import guessmarket.engine.generated.GMOrderBook;
import guessmarket.engine.generated.GMUser;
import guessmarket.engine.generated.GuessMarket;
import guessmarket.engine.model.CommissionType;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.GuessMarketSystem;
import guessmarket.engine.model.LmsrEvent;
import guessmarket.engine.model.OrderBookEvent;
import guessmarket.engine.model.User;
import guessmarket.engine.model.UserRegistry;
import guessmarket.engine.money.Cents;
import guessmarket.engine.pricing.LmsrPricingEngine;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads system details files using JAXB.
 *
 * <p>The work happens in four steps - check the path, parse, validate, convert - and the
 * system is only built once every check has passed, so a caller that catches the failure
 * is guaranteed that nothing was half-loaded.</p>
 */
public class JaxbSystemDataLoader implements SystemDataLoader {

    private static final String XML_EXTENSION = ".xml";

    @Override
    public GuessMarketSystem load(String filePath) {
        String path = filePath == null ? "" : filePath.trim();
        File file = verifyReadableXmlFile(path);
        GuessMarket parsed = parse(file, path);
        new EventsValidator(path).validate(parsed);
        return convert(path, parsed);
    }

    private File verifyReadableXmlFile(String path) {
        if (path.isEmpty()) {
            throw new XmlFileNotFoundException(path, "no path was supplied");
        }
        if (!path.toLowerCase().endsWith(XML_EXTENSION)) {
            throw new InvalidFileExtensionException(path);
        }

        File file = new File(path);
        if (!file.exists()) {
            throw new XmlFileNotFoundException(path, "the file does not exist");
        }
        if (file.isDirectory()) {
            throw new XmlFileNotFoundException(path, "the path points at a folder, not at a file");
        }
        if (!file.canRead()) {
            throw new XmlFileNotFoundException(path, "the file cannot be read (check its permissions)");
        }
        return file;
    }

    private GuessMarket parse(File file, String path) {
        Object result;
        try (InputStream input = Files.newInputStream(file.toPath())) {
            JAXBContext context = JAXBContext.newInstance(GuessMarket.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            result = unmarshaller.unmarshal(input);
        } catch (JAXBException | java.io.IOException e) {
            throw new XmlParseException(path, describe(e), e);
        }

        if (!(result instanceof GuessMarket)) {
            throw new XmlParseException(path, "its root element is not Guess-Market", null);
        }
        return (GuessMarket) result;
    }

    private String describe(Exception e) {
        Throwable deepest = e;
        while (deepest.getCause() != null) {
            deepest = deepest.getCause();
        }
        String message = deepest.getMessage();
        return message == null || message.isEmpty() ? deepest.getClass().getSimpleName() : message;
    }

    private GuessMarketSystem convert(String path, GuessMarket parsed) {
        List<GuessEvent> events = new ArrayList<>();
        for (GMEvent raw : parsed.getGMEvents().getGMEvent()) {
            events.add(convertEvent(raw));
        }

        UserRegistry users = new UserRegistry();
        Map<Integer, String> marketMakerByEventId = new LinkedHashMap<>();
        for (GMUser rawUser : parsed.getGMUsers().getGMUser()) {
            User user = new User(rawUser.getName(), Cents.fromWholeUnits(rawUser.getInitialCash()));
            users.add(user);
            if (rawUser.getGMMarketMaker() == null) {
                continue;
            }
            for (guessmarket.engine.generated.Event reference : rawUser.getGMMarketMaker().getEvent()) {
                marketMakerByEventId.put(reference.getId(), user.getName());
            }
        }

        return new GuessMarketSystem(path, events, users, marketMakerByEventId);
    }

    private GuessEvent convertEvent(GMEvent raw) {
        List<String> optionNames = new ArrayList<>();
        for (String optionName : raw.getGMOptions().getGMOption()) {
            optionNames.add(XmlFieldReader.trimmed(optionName));
        }

        CommissionType commissionType = CommissionType.fromXmlValue(raw.getCommission().getType());
        int commissionPercent = raw.getCommission().getValue();
        int id = raw.getId();
        String name = XmlFieldReader.eventName(raw);
        String description = XmlFieldReader.trimmed(raw.getDescription());

        if (raw.getGMMethod().getGMLMSR() != null) {
            return new LmsrEvent(id, name, description, commissionPercent, commissionType, optionNames,
                    new LmsrPricingEngine(raw.getGMMethod().getGMLMSR().getB()));
        }

        GMOrderBook orderBook = raw.getGMMethod().getGMOrderBook();
        boolean mintingAllowed = Boolean.parseBoolean(XmlFieldReader.trimmed(orderBook.getAllowMint()));
        return new OrderBookEvent(id, name, description, commissionPercent, commissionType, optionNames,
                orderBook.getInitial(), orderBook.getD(), mintingAllowed);
    }
}
