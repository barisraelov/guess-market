T|Guess Market - תרגיל 2 - JavaFX
S|פיתוח תוכנה מבוסס Java | בר ישראלוב 316199579 | נמרוד סח 213763873

H|בונוסים
B|Skins: שלוש ערכות CSS (Default, Dark, High contrast) ב-ComboBox. האפליקציה עולה ב-Default.
B|אנימציות (כבויות כברירת מחדל, CheckBox): Fade אחרי טעינה, Translate בפתיחת פרטי אירוע, Scale על שורת מסחר חדשה. כולן מתחת לשנייה.
B|גרפים: LineChart של מחיר מניה לאורך עסקאות בפרטי אירוע, ו-LineChart של יתרת המשתמש בפרטי משתמש.
B|יצירת אירוע: דיאלוג טופס; המשתמש הנבחר בלשונית Users הופך ל-MM. זה הבונוס היחיד שמזכה מעל 100.
P|בונוס השמירה והטעינה מתרגיל 1 לא מומש כאן (0 נקודות במפרט).

H|פרטי המגישים
B|בר ישראלוב - ת.ז. 316199579 - barisraelov11@gmail.com
B|נמרוד סח - ת.ז. 213763873 - nimrodsah18@gmail.com

H|קישור GitHub
L|https://github.com/barisraelov/guess-market

H|הרצה
N|לחלץ את תוכן ה-ZIP לתיקייה אחת (כולל תיקיית lib).
N|להריץ run.bat בלחיצה כפולה או משורת פקודה. הסקריפט עובד מכל מיקום באמצעות %~dp0.
P|דרישה: Java 25 ב-PATH. JavaFX 25 ו-JAXB כלולים בחבילה. הממשק באנגלית.

H|שימוש קצר
N|טעינה: כפתור Open בוחר קובץ XML ב-FileChooser בלבד (תומך ברווחים בנתיב). Task עם progress bar והשהיה של כ-1.5 שניות. קובץ שגוי לא דורס מצב קיים.
N|פתיחת אירוע: לשונית Users, לבחור את ה-MM, לבחור אירוע NOT_STARTED, Open. LMSR: ה-MM משלם b*ln(2). Order Book: ה-MM משלם את initial ומקבל זוגות מניות.
N|מסחר: מתבצע בלשונית Users. LMSR: אפשרות, כמות, Buy. Order Book: אפשרות, צד, כמות, מחיר, Place או Cancel.
N|סגירה: ה-MM בוחר אפשרות זוכה ולוחץ Close. הוראות ממתינות מבוטלות. לשונית Events מציגה ספרים, סטטיסטיקות, משתתפים והיסטוריה.

K|
H|מחלקות מרכזיות חדשות
B|GuessEvent, LmsrEvent, OrderBookEvent - בסיס האירוע ושני מנגנוני המסחר.
B|User, UserRegistry, EventAccount - משתמשים, יתרות בסנטים וחסימה.
B|Order, OrderBook, MatchingEngine, TradeRecord, BookStatistics - ספר הוראות, התאמה וסטטיסטיקות.
B|GuessMarketEngineImpl, EventsValidator, CreatedEventFactory - API, ולידציית XML ויצירת אירוע.
B|GuessMarketFxMain, GuessMarketApp, MainController, EventsTabController, UsersTabController - מעטפת JavaFX.
B|LoadFileTask, OrderBookView, BookStatsBar, OrderFormView, LmsrTradeView, ParticipantsView - טעינה אסינכרונית ותתי-רכיבים.
B|SkinSwitcher, UiMotion, ChartBinder, CreateEventDialog - ארבעת הבונוסים.

H|הכרעות מימוש
B|1. initial >= 0 (אפס חוקי; שלילי נדחה בלוגיקה, לא בסכימה). באותו אופן d > 0 ו-initial-cash > 0.
B|2. אין בדיקת התחלקות של initial ב-d. המפרט אינו דורש זאת.
B|3. ה-MM משלם את initial במלואו. מספר הזוגות הוא חילוק שלמים initial/d. השארית נשארת בקופה. החזרת שארית הקופה ל-MM בסגירת Order Book היא הנחה שלנו בהיקש מכלל ה-LMSR, ולא דרישה מפורשת של המפרט (שמציין את ההחזר במפורש ל-LMSR בלבד).
B|4. מזומן אינו מוקפא על הוראות ממתינות. מניות ננעלות במלואן במכירה. חסימה מבטלת הוראות ממתינות.
B|5. הוראה נכנסת: התאמה באותה אפשרות, אחר כך mint מול הנגדית, ואז מנוחה בספר. ה-mint איטרטיבי.
B|6. mint כאשר סכום המחירים >= d (לפי הנספח; בגוף המפרט כתוב "גדול מ").
B|7. כסף כ-long בסנטים. LMSR ב-double עם עיגול HALF_UP לכל מילוי. כפל וחיבור ב-multiplyExact/addExact.
B|8. plan-then-apply: החישוב טהור ואז החלה אטומית. כניסה ליתרה שלילית היא תוצאה עסקית מותרת ואחריה חסימה.
B|9. שווי אחזקות: באירוע פעיל ב-Order Book כמות כפול LAST, אחרת MID, אחרת N/A; ב-LMSR פעיל כמות כפול מחיר העקום הנוכחי. בסגירה מניה זוכה ב-Order Book שווה d, מניה זוכה ב-LMSR שווה דולר אחד, ומניה מפסידה שווה 0.
B|10. רווח/הפסד = תזרים המזומנים הנקי של המשתמש מהאירוע.
