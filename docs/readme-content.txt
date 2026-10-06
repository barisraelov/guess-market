T|Guess Market – Exercise 3 – Client Server
S|פיתוח תוכנה מבוסס Java | בר ישראלוב 316199579 | נמרוד סח 213763873

H|בונוס: Online Chat
B|Chat גלובלי אחד לכל המשתמשים המחוברים. שליחה ב-POST ועדכון ב-delta polling.
B|שם השולח, חותמת הזמן וה-sequence נקבעים בשרת. אורך הודעה עד 500 Unicode code points.
B|השרת והקליינט שומרים עד 10,000 הודעות אחרונות; דלתא אחת מחזירה עד 500 הודעות בסדר עולה.
B|ה-sequence מונוטוני ואינו מתאפס ב-eviction. Restart של השרת מאפס את היומן.
B|שני קליינטים רואים את אותן ההודעות ובאותו סדר, בלי כפילויות.
P|ערכות תצוגה (Default, Dark, High contrast), אנימציות וגרפי מחיר/יתרה נשמרו כתכונות ממשק מתרגיל 2. הן אינן בונוסי תרגיל 3.

H|פרטי המגישים
B|בר ישראלוב, ת.ז. 316199579, barisraelov11@gmail.com
B|נמרוד סח, ת.ז. 213763873, nimrodsah18@gmail.com

H|קישור GitHub
L|https://github.com/barisraelov/guess-market

H|דרישות והרצה
N|Java 25 חייבת להיות זמינה ב-PATH.
N|נדרש Tomcat 10.1.26.
N|להעתיק את guess-market.war אל webapps של Tomcat ולהפעיל את Tomcat.
N|להפעיל client\run.bat. הסקריפט עובד מכל תיקייה, כולל נתיב עם רווחים, ומעביר %*.
P|כתובת ברירת מחדל:
L|http://localhost:8080/guess-market
P|כתובת חלופית:
L|client\run.bat http://host:port/context
P|אין צורך להוסיף JAR ל-Tomcat. תלויות השרת נמצאות בתוך ה-WAR.

H|מדריך שימוש קצר
B|Login בשם ייחודי בין המחוברים. השרת מבצע strip; שם ריק נדחה, ואורך השם עד 100 Unicode code points.
B|Deposit בדולרים שלמים בלבד.
B|Upload של קובץ XML דרך FileChooser. ההעלאה מצטברת, עד 5MB, ונקראת לזיכרון בלבד.
B|מעלה הקובץ הופך ל-Market Maker של האירועים שנוספו.
B|Open, רכישת מניות LMSR, Place/Cancel בספר הוראות, ו-Close עם בחירת זוכה.
B|לשוניות Events, Account ו-Chat מתעדכנות ב-Pull. בחירה, פילטרים, גלילה וטקסט נשמרים.
B|Logout משחרר את השם. אפשר להתחבר מחדש לאותו חשבון. ה-session פג כעבור כשתי דקות ללא פעילות.

K|
H|ארכיטקטורה ומחלקות מרכזיות
B|dto — JAR טהור משותף לשרת ולקליינט, בלי JavaFX ובלי תלויות UI.
B|Engine — רץ רק בתוך ה-WAR.
B|ServerFacade — שירות שרת יחיד עם ReentrantReadWriteLock אחד, ChatLog ו-stateVersion.
B|AppContextListener — יוצר Engine ו-ServerFacade בעליית ה-WAR.
B|SessionLifetimeListener — משחרר session ב-timeout או invalidate.
B|Servlets ו-HttpBodies — JSON עד 64 KiB; העלאת XML עד 5MB בזיכרון, בלי servlet-api ב-WAR.
B|Ex3EventImporter — פענוח XML (prepare) מחוץ לנעילה ו-commit אטומי תחת write-lock.
B|GameApi ו-HttpJsonClient — קליינט HTTP אחד לכל מופע; תשובות OkHttp נסגרות ב-try-with-resources.
B|RefreshScheduler ו-ChatRefreshScheduler — Pull נפרד ל-Snapshot ול-Chat.
B|JavaFX: LoginController, MainController, EventsTabController, AccountTabController, ChatTabController.
B|MoneyPreview — סימולציה מספרית מצטברת לפני שינוי מצב במסחר ובסגירה.
B|ChatLog בשרת ו-ChatViewBuffer בקליינט — תקרת 10,000 הודעות ודלתא עד 500.
P|אין JavaFX או OkHttp בשרת, ואין engine או servlet בקליינט.

H|החלטות והנחות
B|כל המצב בזיכרון. Restart מלא מאפס משתמשים, אירועים ו-Chat.
B|Logout ו-timeout משחררים את השם; החשבון נשאר עד restart.
B|זהות לכל פעולה נגזרת מה-session בלבד.
B|SnapshotDTO נושא stateVersion מסוג long. ה-UI מתעדכן רק כשהגרסה השתנה באותו session.
B|Pull שומר בחירת אירוע/מעורבות, פילטרים, גלילה, לשונית וטקסט שהוקלד.
B|גוף JSON מוגבל ל-64 KiB (לא multipart). חריגה מחזירה 413.
B|שם משתמש אחרי strip: לא ריק ועד 100 Unicode code points. השרת הוא הסמכות.
B|Upload עד 5MB ונשמר ב-byte[] בלבד. אין קובץ XML בתיקיות Tomcat.
B|Chat: הודעה עד 500 code points; 10,000 אחרונות בשרת ובקליינט; delta עד 500; sequence מונוטוני עד restart.
B|כסף בסנטים מסוג long. חישובים נבדקים ב-preflight אטומי. עיגול HALF_UP מדויק בלי double.
B|פענוח XML מחוץ לנעילה; commit תחת write-lock. GET תחת read-lock; כתיבת HTTP אחרי שחרור הנעילה.
B|אין תמיכה באירועים עם יותר משתי אפשרויות, לפי הבהרת המרצה.
B|משתמש שנכנס ליתרה שלילית נחסם. Deposit אינו מסיר את החסימה.
B|החזרת יתרת קופת Order Book ל-MM היא הנחת מימוש בהיקש מכלל LMSR.
B|שמירה/טעינה ו-Create Event אינם חלק מקליינט תרגיל 3.
B|DTO טהורים וללא JavaFX.
