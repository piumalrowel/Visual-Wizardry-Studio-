package com.example.data.catalog

import com.example.data.model.DailyDevotional
import com.example.data.model.DailyVersePrompt
import com.example.data.model.PlanDayReading
import com.example.data.model.ReadingPlan
import java.util.Calendar

object DevotionalsAndPlansCatalog {

    val dailyVerses: List<DailyVersePrompt> = listOf(
        DailyVersePrompt(43, 3, 16, "God's Boundless Love", "දෙවියන්වහන්සේගේ අසීමිත ප්‍රේමය"),
        DailyVersePrompt(19, 23, 1, "The Good Shepherd", "යහපත් එඬේරාණෝ"),
        DailyVersePrompt(20, 3, 5, "Trusting the Lord", "සමිඳාණන්වහන්සේ කෙරෙහි විශ්වාසය"),
        DailyVersePrompt(50, 4, 13, "Strength in Christ", "ක්‍රිස්තුස්වහන්සේ තුළ ශක්තිය"),
        DailyVersePrompt(23, 40, 31, "Renewed Strength", "අලුත් වන ශක්තිය"),
        DailyVersePrompt(45, 8, 28, "Purpose in All Things", "සියල්ල යහපත පිණිස"),
        DailyVersePrompt(19, 119, 105, "Light for Our Path", "අපේ මාවතට ආලෝකය"),
        DailyVersePrompt(6, 1, 9, "Courage & Presence", "ධෛර්යය හා දේව අභිමුඛය"),
        DailyVersePrompt(40, 11, 28, "Rest for the Weary", "වෙහෙසුණු අයට සහනය"),
        DailyVersePrompt(19, 46, 1, "Refuge and Strength", "රැකවරණය සහ ශක්තිය"),
        DailyVersePrompt(43, 14, 27, "Peace Beyond Understanding", "සැබෑ සමාදානය"),
        DailyVersePrompt(24, 29, 11, "Plans for Hope", "බලාපොරොත්තුවේ සැලසුම්"),
        DailyVersePrompt(19, 27, 1, "Fearless Faith", "බිය නැති ඇදහිල්ල"),
        DailyVersePrompt(46, 13, 4, "The Way of Love", "ප්‍රේමයේ මාවත")
    )

    val devotionals: List<DailyDevotional> = listOf(
        DailyDevotional(
            id = 1,
            titleEn = "Walking Under the Shepherd's Care",
            titleSi = "යහපත් එඬේරාණන්ගේ රැකවරණය යටතේ ගමන් කිරීම",
            bookNumber = 19,
            chapter = 23,
            verse = 1,
            reflectionEn = "David knew firsthand the vulnerability of sheep and the tireless devotion of a faithful shepherd. When Scripture declares that the Lord is our shepherd, it reminds us that guidance, provision, and safety do not rest on our own strength alone, but on God's attentive care over every step of our day.",
            reflectionSi = "බැටළුවන්ගේ අසරණ බවත්, විශ්වාසවන්ත එඬේරෙකුගේ නොනිමි රැකවරණයත් දාවිත් මැනවින් දැන සිටියේය. සමිඳාණන්වහන්සේ අපගේ එඬේරාණන් බව ශුද්ධ ලියවිල්ල පවසන විට, අපගේ මඟපෙන්වීම, සැපයුම සහ ආරක්ෂාව අපගේම ශක්තිය මත නොව උන්වහන්සේගේ ප්‍රේමණීය අවධානය මත රඳා පවතින බව සිහිගන්වයි.",
            prayerEn = "Heavenly Father, thank You for being my Shepherd today. Quiet my anxious thoughts, guide my decisions with Your wisdom, and help me trust Your faithful provision in every valley and green pasture. Amen.",
            prayerSi = "ස්වර්ගීය පියාණෙනි, අද දින මාගේ එඬේරාණන් වීම ගැන ඔබවහන්සේට ස්තුති වේවා. මාගේ කනස්සලු සිතුවිලි නිශ්චල කර, ඔබවහන්සේගේ ප්‍රඥාවෙන් මාගේ තීරණවලට මඟ පෙන්වා දුන මැනව. ආමෙන්.",
            messageEn = "You never walk into an uncertain day alone—the Good Shepherd goes before you.",
            messageSi = "අවිනිශ්චිත දවසකට ඔබ කිසිවිටෙක තනිව පිය නොනඟයි—යහපත් එඬේරාණෝ ඔබට පෙරටුවෙන් ගමන් කරන සේක."
        ),
        DailyDevotional(
            id = 2,
            titleEn = "Strength Renewed in Quiet Trust",
            titleSi = "නිහඬ විශ්වාසය තුළ අලුත් වන ශක්තිය",
            bookNumber = 23,
            chapter = 40,
            verse = 31,
            reflectionEn = "Waiting on the Lord is not passive idleness; it is active confidence in God's timing. When weariness weighs down our spirit, turning our eyes upward exchanges human exhaustion for enduring spiritual renewal.",
            reflectionSi = "සමිඳාණන්වහන්සේ කෙරෙහි බලා සිටීම යනු අලසව සිටීම නොව, උන්වහන්සේගේ කාලසටහන කෙරෙහි සජීවී විශ්වාසය තැබීමයි. වෙහෙස අපගේ ආත්මය බර කරන විට, උන්වහන්සේ දෙස බැලීමෙන් අපට නව ජවයක් ලැබේ.",
            prayerEn = "Lord Jesus, when my strength feels small and the road feels long, lift my heart like wings of eagles. Teach me to wait upon You with patience and steady faith. Amen.",
            prayerSi = "ස්වාමීනි ජේසුනි, මාගේ ශක්තිය හීන වී මාවත දිගු බව හැඟෙන විට, රාජාලීන්ගේ පියාපත් මෙන් මාගේ හදවත ඔසවා තැබුව මැනව. ඉවසීමෙන් ඔබවහන්සේ කෙරෙහි බලා සිටීමට මට උගන්වනු මැනව. ආමෙන්.",
            messageEn = "God's grace meets you at the exact point where your own strength ends.",
            messageSi = "ඔබේම ශක්තිය අවසන් වන ස්ථානයේදීම දෙවියන්වහන්සේගේ අනුග්‍රහය ඔබව හමුවේ."
        ),
        DailyDevotional(
            id = 3,
            titleEn = "The Lamp That Guides Every Step",
            titleSi = "සෑම පියවරකටම මඟ පෙන්වන පහන",
            bookNumber = 19,
            chapter = 119,
            verse = 105,
            reflectionEn = "An ancient oil lamp did not illuminate an entire highway miles ahead—it gave clear light for the very next step. God's Word works the same way: daily meditation in Scripture keeps our footing steady and our conscience clear.",
            reflectionSi = "පැරණි තෙල් පහනකින් මුළු මාවතම එකවර ආලෝකමත් නොවූ නමුත්, ඉදිරි පියවර සඳහා පැහැදිලි එළියක් ලබා දුන්නේය. දේව වචනයද එසේමය; දිනපතා ශුද්ධ ලියවිල්ල මෙනෙහි කිරීම අපගේ ගමන ස්ථිර කරයි.",
            prayerEn = "Lord, open my eyes to behold the beauty of Your Word today. Let Your truth shape my words, soften my heart toward others, and light the step right in front of me. Amen.",
            prayerSi = "ස්වාමීනි, අද දින ඔබවහන්සේගේ වචනයේ අලංකාරය දැකීමට මාගේ දෙනෙත් පැහැදුව මැනව. ඔබවහන්සේගේ සත්‍යය මාගේ වචන හා ක්‍රියා හැඩගස්වත්වා. ආමෙන්.",
            messageEn = "Even one verse meditated upon deeply can brighten an entire day.",
            messageSi = "ගැඹුරින් මෙනෙහි කරන එක් ශුද්ධ ලියවිලි පදයකට පවා මුළු දවසම ආලෝකමත් කළ හැකිය."
        ),
        DailyDevotional(
            id = 4,
            titleEn = "Peace That Guards the Heart",
            titleSi = "හදවත රකින සැබෑ සමාදානය",
            bookNumber = 43,
            chapter = 14,
            verse = 27,
            reflectionEn = "The world offers peace only when circumstances look calm and predictable. Jesus offers His own peace right in the midst of storms—a rooted serenity built on knowing He holds tomorrow.",
            reflectionSi = "ලෝකය සමාදානය ලබා දෙන්නේ සියල්ල සන්සුන්ව පවතින විට පමණි. එහෙත් ජේසුස්වහන්සේ කුණාටු මධ්‍යයේ පවා උන්වහන්සේගේම සමාදානය අපට දානය කරන සේක.",
            prayerEn = "Prince of Peace, speak calm into every anxious corner of my mind. Help me carry Your gentleness into my family, my work, and every conversation today. Amen.",
            prayerSi = "සමාදානයේ කුමාරයාණෙනි, මාගේ සිතේ සෑම කනස්සල්ලකටම සන්සුන් බව දුන මැනව. අද දින මාගේ පවුලට හා අන් අයට ඔබවහන්සේගේ කරුණාව ගෙන යාමට මට උපකාර කළ මැනව. ආමෙන්.",
            messageEn = "True peace is not the absence of trouble, but the presence of Christ.",
            messageSi = "සැබෑ සමාදානය යනු ගැටලු නොමැති වීම නොව, ක්‍රිස්තුස්වහන්සේ අප සමඟ වැඩ සිටීමයි."
        ),
        DailyDevotional(
            id = 5,
            titleEn = "Anchored in Unfailing Love",
            titleSi = "නොවෙනස්වන දේව ප්‍රේමයෙහි නැංගුරම් ලෑම",
            bookNumber = 43,
            chapter = 3,
            verse = 16,
            reflectionEn = "The Gospel begins not with human striving, but with God's generous love. Remembering how deeply you are loved frees you from fear and empowers you to love your neighbor with grace.",
            reflectionSi = "ශුභාරංචිය ආරම්භ වන්නේ මිනිස් උත්සාහයෙන් නොව දෙවියන්වහන්සේගේ අසීමිත ප්‍රේමයෙනි. ඔබ කෙතරම් ප්‍රේමය ලබන්නෙක්ද යන්න සිහි කිරීම බියෙන් නිදහස් වී අන් අයට ප්‍රේම කිරීමට ශක්තිය දෙයි.",
            prayerEn = "Gracious God, let the truth of Your saving love sink deep into my soul today. Teach me to forgive freely and reflect Your kindness wherever I go. Amen.",
            prayerSi = "දයාබර දෙවියන්වහන්ස, ඔබවහන්සේගේ ගැළවීමේ ප්‍රේමය අද මාගේ ආත්මය තුළ ගැඹුරින් මුල් බැස ගනීවා. නිදහසේ සමාව දීමට මට උගන්වනු මැනව. ආමෙන්.",
            messageEn = "You are deeply known, deeply loved, and never forgotten by God.",
            messageSi = "දෙවියන්වහන්සේ ඔබව මැනවින් දන්නා සේක, ගැඹුරින් ප්‍රේම කරන සේක, කිසිදා අමතක නොකරන සේක."
        )
    )

    val readingPlans: List<ReadingPlan> = listOf(
        ReadingPlan(
            id = "gospels_journey",
            titleEn = "Walk with Jesus (Gospels)",
            titleSi = "ජේසුස්වහන්සේ සමඟ ගමන (ශුභාරංචි)",
            descriptionEn = "Journey through key chapters of Matthew, Mark, Luke, and John in 14 days.",
            descriptionSi = "මතෙව්, මාක්, ලූක් සහ යොහන් ශුභාරංචිවල ප්‍රධාන පරිච්ඡේද දින 14කින් කියවන්න.",
            readings = listOf(
                PlanDayReading(1, 43, 1, 2),
                PlanDayReading(2, 40, 5, 7),
                PlanDayReading(3, 41, 1, 3),
                PlanDayReading(4, 42, 1, 2),
                PlanDayReading(5, 43, 3, 4),
                PlanDayReading(6, 40, 13, 14),
                PlanDayReading(7, 42, 15, 16),
                PlanDayReading(8, 43, 10, 11),
                PlanDayReading(9, 43, 14, 15),
                PlanDayReading(10, 43, 17, 18),
                PlanDayReading(11, 40, 26, 27),
                PlanDayReading(12, 43, 19, 20),
                PlanDayReading(13, 42, 24, 24),
                PlanDayReading(14, 43, 21, 21)
            )
        ),
        ReadingPlan(
            id = "psalms_wisdom",
            titleEn = "Psalms of Comfort & Wisdom",
            titleSi = "සැනසීමේ ගීතාවලිය හා ප්‍රඥාව",
            descriptionEn = "14 days of heartfelt Psalms and Proverbs for daily peace and guidance.",
            descriptionSi = "දෛනික සමාදානය හා මඟපෙන්වීම සඳහා ගීතාවලිය සහ හිතෝපදේශ දින 14ක කියවීමේ සැලැස්ම.",
            readings = listOf(
                PlanDayReading(1, 19, 1, 2),
                PlanDayReading(2, 19, 23, 24),
                PlanDayReading(3, 20, 3, 4),
                PlanDayReading(4, 19, 27, 28),
                PlanDayReading(5, 19, 34, 34),
                PlanDayReading(6, 19, 46, 46),
                PlanDayReading(7, 19, 51, 51),
                PlanDayReading(8, 19, 91, 91),
                PlanDayReading(9, 19, 103, 103),
                PlanDayReading(10, 19, 119, 119),
                PlanDayReading(11, 19, 121, 121),
                PlanDayReading(12, 19, 139, 139),
                PlanDayReading(13, 20, 16, 16),
                PlanDayReading(14, 19, 150, 150)
            )
        ),
        ReadingPlan(
            id = "nt_epistles",
            titleEn = "Living Faith (Epistles)",
            titleSi = "ජීවමාන ඇදහිල්ල (හසුන්පත්)",
            descriptionEn = "10-day study through Romans, Ephesians, Philippians, and James.",
            descriptionSi = "රෝම, එපීස, පිලිප්පි සහ යාකොබ් හසුන්පත් තුළින් දින 10ක අධ්‍යයනය.",
            readings = listOf(
                PlanDayReading(1, 45, 8, 8),
                PlanDayReading(2, 45, 12, 12),
                PlanDayReading(3, 46, 13, 13),
                PlanDayReading(4, 49, 1, 2),
                PlanDayReading(5, 49, 4, 6),
                PlanDayReading(6, 50, 1, 2),
                PlanDayReading(7, 50, 3, 4),
                PlanDayReading(8, 59, 1, 2),
                PlanDayReading(9, 59, 3, 5),
                PlanDayReading(10, 62, 4, 4)
            )
        )
    )

    fun dayOfYearIndex(): Int {
        val cal = Calendar.getInstance()
        return (cal.get(Calendar.DAY_OF_YEAR) - 1).coerceAtLeast(0)
    }

    fun todaysVersePrompt(): DailyVersePrompt =
        dailyVerses[dayOfYearIndex() % dailyVerses.size]

    fun todaysDevotional(): DailyDevotional =
        devotionals[dayOfYearIndex() % devotionals.size]
}
