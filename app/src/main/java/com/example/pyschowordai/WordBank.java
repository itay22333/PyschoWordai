package com.example.pyschowordai;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

final class WordBank {
    static final List<Word> WORDS = Collections.unmodifiableList(Arrays.asList(
        new Word("resilient", "Resilient", "בעל יכולת התאוששות", "בינונית", "The resilient tree grew again after the storm.", "דמיינו ענף שהתכופף בסערה וחזר לצורתו."),
        new Word("scrutinize", "Scrutinize", "לבחון בקפידה", "מתקדמת", "She scrutinized the contract before signing it.", "דמיינו זכוכית מגדלת שעוברת על כל אות בחוזה."),
        new Word("reluctant", "Reluctant", "מהסס או מסויג", "בינונית", "He was reluctant to speak in public.", "דמיינו יד שנשלחת למיקרופון ונעצרת באמצע."),
        new Word("abundant", "Abundant", "מצוי בשפע", "בסיסית", "Fresh produce is abundant in summer.", "דמיינו ארגז שממשיך להתמלא בתפוזים עד שהם נשפכים."),
        new Word("alleviate", "Alleviate", "להקל או להפחית", "מתקדמת", "A brief rest can alleviate the pain.", "דמיינו תרמיל כבד שמוציאים ממנו אבן אחת בכל פעם."),
        new Word("coherent", "Coherent", "עקבי וברור", "בינונית", "Her speech presented a coherent argument.", "דמיינו חלקי פאזל שמתחברים לתמונה אחת ברורה."),
        new Word("inevitable", "Inevitable", "בלתי נמנע", "בינונית", "Some delays were inevitable during the storm.", "דמיינו את השמש השוקעת גם אם מנסים לעצור את השעון."),
        new Word("ambiguous", "Ambiguous", "דו־משמעי", "מתקדמת", "The instructions were ambiguous.", "דמיינו שלט עם חץ לשני כיוונים שונים."),
        new Word("מזור", "מזור", "תרופה או הקלה לכאב", "בינונית", "המנוחה הביאה מזור לכאבו.", "דמיינו תחבושת קרירה שעוצרת כאב בפצע."),
        new Word("לאלתר", "לאלתר", "מייד, ללא דיחוי", "בינונית", "המנהל דרש לטפל בתקלה לאלתר.", "דמיינו נורה אדומה שעליה כתוב עכשיו."),
        new Word("ערגה", "ערגה", "געגוע עז", "מתקדמת", "היא חשה ערגה לבית ילדותה.", "דמיינו חלון המשקיף לבית הילדות ממרחק רב."),
        new Word("אמתלה", "אמתלה", "תירוץ או עילה לכאורה", "מתקדמת", "הוא השתמש בגשם כאמתלה לבטל את הפגישה.", "דמיינו מטרייה שמסתירה פתק עם הסיבה האמיתית."),
        new Word("מורת־רוח", "מורת רוח", "אי שביעות רצון", "בינונית", "העיכוב עורר מורת רוח בקרב הנוסעים.", "דמיינו נוסעים מביטים בלוח הרכבות בזעף."),
        new Word("חלף", "חלף", "במקום, בתמורה ל־", "מתקדמת", "הם קיבלו זיכוי חלף המוצר הפגום.", "דמיינו מוצר יוצא מיד אחת ושובר נכנס ליד השנייה.")
    ));
    private WordBank() {}
}
