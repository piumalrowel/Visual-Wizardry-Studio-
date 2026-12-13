package com.example.data.catalog

import com.example.data.model.JesusCategory
import com.example.data.model.JesusStory
import com.example.data.model.ScriptureRefRange
import com.example.data.model.WordsOfJesusTopic

object JesusChristCatalog {

    val categories: List<JesusCategory> = listOf(
        JesusCategory("birth", 1, "Birth of Jesus Christ", "යේසුස් වහන්සේගේ උපත", "Bethlehem & the Incarnation", "බෙත්ලෙහෙමෙහි උපත"),
        JesusCategory("childhood", 2, "Childhood of Jesus", "ළමා කාලය", "Growing in Nazareth & the Temple", "නාසරෙත් හා දේවමාළිගාව"),
        JesusCategory("teachings", 3, "Teachings of Jesus", "යේසුස් වහන්සේගේ ඉගැන්වීම්", "Sermon on the Mount & Kingdom Truth", "කන්ද උඩ දේශනාව"),
        JesusCategory("miracles", 4, "Miracles of Jesus", "හාස්කම්", "Signs of Compassion & Power", "දේව බලයේ හාස්කම්"),
        JesusCategory("parables", 5, "Parables of Jesus", "උපමා කතා", "Stories of Grace & Mercy", "දේව රාජ්‍යයේ උපමා"),
        JesusCategory("disciples", 6, "Disciples of Jesus", "ගෝලයන්", "Calling & Sending the Twelve", "ගෝලයන් කැඳවීම"),
        JesusCategory("crucifixion", 7, "Crucifixion of Jesus", "කුරුසියේ මරණය", "Sacrifice at Calvary", "කල්වාරි පූජාව"),
        JesusCategory("resurrection", 8, "Resurrection of Jesus", "නැවත නැඟිටීම", "Victory Over Death", "මරණය පරදවා නැඟිටීම"),
        JesusCategory("ascension", 9, "Ascension of Jesus", "ස්වර්ගාරෝහණය", "Commission & Glory", "ස්වර්ගයට ඔසවා ගැනීම"),
        JesusCategory("second_coming", 10, "Second Coming", "දෙවන පැමිණීම පිළිබඳ බයිබල් ඉගැන්වීම්", "The Blessed Hope of His Return", "උන්වහන්සේගේ පැමිණීමේ බලාපොරොත්තුව")
    )

    val stories: List<JesusStory> = listOf(
        JesusStory(
            id = "birth_bethlehem",
            categoryId = "birth",
            titleEn = "The Birth of Jesus in Bethlehem",
            titleSi = "බෙත්ලෙහෙමෙහි යේසුස් වහන්සේගේ උපත",
            primaryScripture = ScriptureRefRange(42, 2, 4, 14), // Luke 2:4-14
            importantVerses = listOf(
                ScriptureRefRange(42, 2, 11, 11),
                ScriptureRefRange(40, 1, 21, 21)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(23, 9, 6, 6), // Isaiah 9:6
                ScriptureRefRange(33, 5, 2, 2), // Micah 5:2
                ScriptureRefRange(40, 1, 18, 25)
            ),
            englishExplanation = "Joseph and Mary traveled from Nazareth to Bethlehem for the Roman census. Because the inn had no room, Jesus was born in humility and laid in a manger, while angels proclaimed peace and salvation to watching shepherds.",
            sinhalaExplanation = "රෝම සංගණනය සඳහා ජෝසප් සහ මරියා නාසරෙත් සිට බෙත්ලෙහෙමට ගමන් කළහ. තානායමේ ඉඩ නොතිබූ බැවින් ජේසුස් වහන්සේ නිහතමානීව ගව ඔරුවක තබන ලද අතර, දේවදූතයෝ එඬේරුන්ට ගැළවීමේ ශුභාරංචිය ප්‍රකාශ කළහ.",
            historicalNoteEn = "Historical Context: Bethlehem lay about 5 miles south of Jerusalem and was the ancestral city of King David, fulfilling prophetic expectations (Micah 5:2) during the reign of Caesar Augustus.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "birth_magi",
            categoryId = "birth",
            titleEn = "The Visit of the Wise Men",
            titleSi = "ශාස්ත්‍රවන්තයන්ගේ පැමිණීම",
            primaryScripture = ScriptureRefRange(40, 2, 1, 11),
            importantVerses = listOf(ScriptureRefRange(40, 2, 10, 11)),
            relatedReferences = listOf(
                ScriptureRefRange(23, 60, 3, 6),
                ScriptureRefRange(40, 2, 12, 15)
            ),
            englishExplanation = "Wise men from the East followed a star to Jerusalem seeking the newborn King of the Jews. Guided to Bethlehem, they bowed in worship and offered gold, frankincense, and myrrh.",
            sinhalaExplanation = "පෙරදිග සිට පැමිණි ශාස්ත්‍රවන්තයෝ තාරකාවක් අනුගමනය කරමින් ජුදෙව්වරුන්ගේ රජු සොයා පැමිණියහ. බෙත්ලෙහෙමේදී ඔවුහු උන්වහන්සේට නමස්කාර කර රන්, කට්ටකුමංජල් සහ සුවඳලාලු පූජා කළහ.",
            historicalNoteEn = "Historical & Theological Note: Early Christian writers noted the symbolism of the three gifts—gold for a King, frankincense for Deity/priesthood, and myrrh foreshadowing burial.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "childhood_temple",
            categoryId = "childhood",
            titleEn = "Boyhood in Nazareth and the Temple",
            titleSi = "ළමා කාලය සහ දේවමාළිගාවේ සිදුවීම",
            primaryScripture = ScriptureRefRange(42, 2, 41, 52),
            importantVerses = listOf(
                ScriptureRefRange(42, 2, 49, 49),
                ScriptureRefRange(42, 2, 52, 52)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(42, 2, 39, 40),
                ScriptureRefRange(40, 2, 19, 23)
            ),
            englishExplanation = "At twelve years old, Jesus accompanied Mary and Joseph to Jerusalem for the Passover festival. Found in the temple courts listening to teachers and asking profound questions, He showed early awareness of His heavenly Father's mission while remaining obedient to His parents in Nazareth.",
            sinhalaExplanation = "වයස අවුරුදු දොළහේදී ජේසුස් වහන්සේ පාස්කු මංගල්‍යය සඳහා ජෙරුසලමට ගිය සේක. දේවමාළිගාවේ ගුරුවරුන් මැද ප්‍රඥාවෙන් ප්‍රශ්න අසමින් සිටි උන්වහන්සේ, පියාණන්ගේ කටයුතු කෙරෙහි ඇති කැඳවීම පෙන්වා දුන් සේක.",
            historicalNoteEn = "Historical Context: In first-century Jewish custom, age twelve marked preparation for adult religious responsibility in the synagogue and Torah study.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "teachings_beatitudes",
            categoryId = "teachings",
            titleEn = "The Beatitudes — Sermon on the Mount",
            titleSi = "භාග්‍යවන්තයෝ — කන්ද උඩ දේශනාව",
            primaryScripture = ScriptureRefRange(40, 5, 1, 12),
            importantVerses = listOf(
                ScriptureRefRange(40, 5, 3, 9),
                ScriptureRefRange(40, 5, 14, 16)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(40, 6, 9, 13),
                ScriptureRefRange(40, 7, 24, 27)
            ),
            englishExplanation = "Sitting on a hillside overlooking Galilee, Jesus taught that true blessing belongs to the humble, merciful, pure in heart, and peacemakers. His Sermon on the Mount reveals the ethics of God's Kingdom rooted in inward grace rather than outward show.",
            sinhalaExplanation = "ගලීල කඳුකරයේ හිඳගෙන ජේසුස් වහන්සේ දේශනා කළේ යටහත් පහත් අය, දයාවන්තයන්, නිර්මල හදවත් ඇත්තන් සහ සමාදානය ඇති කරන්නන් භාග්‍යවන්ත බවයි.",
            historicalNoteEn = "Historical Context: Traditional topography places the Sermon on the Mount on the gentle slopes overlooking the northwestern shore of the Sea of Galilee near Capernaum.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "teachings_commandment",
            categoryId = "teachings",
            titleEn = "The Greatest Commandment",
            titleSi = "ශ්‍රේෂ්ඨතම ආඥාව",
            primaryScripture = ScriptureRefRange(40, 22, 35, 40),
            importantVerses = listOf(ScriptureRefRange(40, 22, 37, 39)),
            relatedReferences = listOf(
                ScriptureRefRange(5, 6, 4, 5),
                ScriptureRefRange(3, 19, 18, 18),
                ScriptureRefRange(41, 12, 28, 31)
            ),
            englishExplanation = "Asked which commandment is greatest in the Law, Jesus united two foundational verses from Scripture: loving God with all one's heart, soul, and mind, and loving one's neighbor as oneself.",
            sinhalaExplanation = "ව්‍යවස්ථාවේ උතුම්ම ආඥාව කුමක්දැයි ඇසූ විට, ඔබේ මුළු හෘදයෙන්ද ආත්මයෙන්ද බුද්ධියෙන්ද දෙවියන්වහන්සේට ප්‍රේම කිරීමත්, ඔබට මෙන් ඔබේ අසල්වැසියාට ප්‍රේම කිරීමත් ප්‍රධාන ආඥා බව උන්වහන්සේ වදාළ සේක.",
            historicalNoteEn = "Biblical Background: Jesus quoted Deuteronomy 6:5 (the daily Jewish Shema prayer) alongside Leviticus 19:18, summarizing all of the Law and Prophets in love.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "miracles_five_thousand",
            categoryId = "miracles",
            titleEn = "Feeding the Five Thousand",
            titleSi = "පන්දහසකට කෑම දීමේ හාස්කම",
            primaryScripture = ScriptureRefRange(43, 6, 5, 13),
            importantVerses = listOf(
                ScriptureRefRange(43, 6, 11, 12),
                ScriptureRefRange(43, 6, 35, 35)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(41, 6, 34, 44),
                ScriptureRefRange(40, 14, 15, 21)
            ),
            englishExplanation = "Moved with compassion for a vast hungry crowd near Galilee, Jesus took a boy's five barley loaves and two small fish, gave thanks, and multiplied them until everyone was satisfied with twelve baskets left over.",
            sinhalaExplanation = "කුසගින්නෙන් සිටි මහත් සමූහයා කෙරෙහි අනුකම්පාවෙන්, ජේසුස් වහන්සේ කුඩා දරුවෙකුගේ යව රොටි පහක් සහ මසුන් දෙදෙනෙකු ගෙන ස්තුති කර ආශීර්වාද කළ විට, පන්දහසක් දෙනා තෘප්තිමත් වී කූඩ දොළහක් ඉතිරි විය.",
            historicalNoteEn = "Historical Context: Barley loaves were the everyday bread of ordinary Galilean villagers; this is the only miracle (besides the Resurrection) recorded across all four Gospels.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "miracles_storm",
            categoryId = "miracles",
            titleEn = "Calming the Storm on Galilee",
            titleSi = "මුහුදු කුණාටුව නිශ්චල කිරීම",
            primaryScripture = ScriptureRefRange(41, 4, 35, 41),
            importantVerses = listOf(ScriptureRefRange(41, 4, 39, 41)),
            relatedReferences = listOf(
                ScriptureRefRange(40, 8, 23, 27),
                ScriptureRefRange(19, 107, 28, 30)
            ),
            englishExplanation = "When a violent squall threatened to sink the disciples' boat, Jesus rose from sleep and commanded the wind and waves, 'Peace, be still.' Immediately the sea became completely calm, revealing His authority over creation.",
            sinhalaExplanation = "දරුණු කුණාටුවකින් ඔරුව ගිලී යන්නට ආසන්න වූ විට, ජේසුස් වහන්සේ නැගිට සුළඟට හා මුහුදට 'නිශ්චල වෙන්න' යැයි අණ කළ සේක. එකෙණෙහිම මහත් නිශ්චලතාවක් ඇති විය.",
            historicalNoteEn = "Geographical Note: The Sea of Galilee lies ~700 feet below sea level surrounded by steep hills, making sudden, fierce windstorms common even for experienced fishermen.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "parables_samaritan",
            categoryId = "parables",
            titleEn = "The Parable of the Good Samaritan",
            titleSi = "යහපත් සමරිතානුවරයාගේ උපමාව",
            primaryScripture = ScriptureRefRange(42, 10, 30, 37),
            importantVerses = listOf(ScriptureRefRange(42, 10, 33, 37)),
            relatedReferences = listOf(
                ScriptureRefRange(42, 10, 25, 29),
                ScriptureRefRange(43, 13, 34, 35)
            ),
            englishExplanation = "Answering 'Who is my neighbor?', Jesus told of a traveler beaten by robbers on the Jericho road. Passed by both priest and Levite, he was tended with costly compassion by a Samaritan stranger—teaching that mercy crosses every social barrier.",
            sinhalaExplanation = "'මාගේ අසල්වැසියා කවුද?' යන ප්‍රශ්නයට පිළිතුරු ලෙස, ජෙරිකෝ මාවතේදී මංකොල්ලකරුවන්ට හසු වූ මිනිසෙකුට සමරිතානුවරයෙකු දැක්වූ කරුණාව ගැන ජේසුස් වහන්සේ මෙම උපමාව වදාළ සේක.",
            historicalNoteEn = "Historical Context: The 17-mile descent from Jerusalem to Jericho dropped over 3,000 feet through rocky desert gorges notorious for bandits; Jews and Samaritans held centuries of mutual hostility.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "parables_prodigal",
            categoryId = "parables",
            titleEn = "The Parable of the Prodigal Son",
            titleSi = "නාස්තිකාර පුත්‍රයාගේ උපමාව",
            primaryScripture = ScriptureRefRange(42, 15, 11, 24),
            importantVerses = listOf(
                ScriptureRefRange(42, 15, 20, 20),
                ScriptureRefRange(42, 15, 24, 24)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(42, 15, 1, 10),
                ScriptureRefRange(42, 15, 25, 32)
            ),
            englishExplanation = "After squandering his inheritance in a distant land, a humbled younger son returned hoping merely to be a hired servant. Yet his father ran to embrace him and celebrate his restoration—a vivid picture of God's forgiving grace toward the repentant.",
            sinhalaExplanation = "තම උරුමය නාස්ති කර අසරණ වී ආපසු පැමිණි බාල පුත්‍රයාව, පියා දුර සිට දැක දුවගොස් වැළඳගෙන සමාව දී ප්‍රීති වූ ආකාරයෙන් පසුතැවිලි වන පව්කාරයන් කෙරෙහි දෙවියන්වහන්සේගේ අසීමිත කරුණාව පෙන්වයි.",
            historicalNoteEn = "Cultural Note: In the ancient Near East, an elderly patriarch running in public was considered beneath his dignity—highlighting the extraordinary depth of the father's love.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "disciples_calling",
            categoryId = "disciples",
            titleEn = "Calling the Twelve Disciples",
            titleSi = "ගෝලයන් දොළොස්දෙනා කැඳවීම",
            primaryScripture = ScriptureRefRange(40, 4, 18, 22),
            importantVerses = listOf(
                ScriptureRefRange(40, 4, 19, 19),
                ScriptureRefRange(43, 15, 16, 16)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(41, 3, 13, 19),
                ScriptureRefRange(42, 6, 12, 16)
            ),
            englishExplanation = "Along the shores of Galilee, Jesus called ordinary fishermen—Peter, Andrew, James, and John—and later Matthew the tax collector and seven others to form the twelve apostles, training them to carry His gospel to the world.",
            sinhalaExplanation = "ගලීල මුහුදු තීරයේදී ජේසුස් වහන්සේ පේතෘස්, අන්දෘ, යාකොබ් සහ යොහන් ඇතුළු සාමාන්‍ය මිනිසුන් දොළොස්දෙනෙකු තම ගෝලයන් ලෙස කැඳවා, සදාතන ශුභාරංචිය ලොවට ගෙන යාමට පුහුණු කළ සේක.",
            historicalNoteEn = "Historical Context: Unlike rabbis whose students chose their teacher, Jesus personally sought out and chose His twelve disciples—symbolizing the renewal of Israel's twelve tribes.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "crucifixion_calvary",
            categoryId = "crucifixion",
            titleEn = "The Crucifixion at Calvary",
            titleSi = "කල්වාරි කුරුසියේ මරණය",
            primaryScripture = ScriptureRefRange(42, 23, 33, 46),
            importantVerses = listOf(
                ScriptureRefRange(42, 23, 34, 34),
                ScriptureRefRange(43, 19, 30, 30)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(23, 53, 4, 6),
                ScriptureRefRange(40, 27, 45, 54),
                ScriptureRefRange(45, 5, 8, 8)
            ),
            englishExplanation = "At the place called Calvary outside Jerusalem, Jesus willingly gave His life on the cross. Even in agony He prayed, 'Father, forgive them,' cared for His mother, and declared 'It is finished' as the temple veil tore in two.",
            sinhalaExplanation = "කල්වාරි නම් ස්ථානයේදී ජේසුස් වහන්සේ කුරුසිය මත තම ජීවිතය පූජා කළ සේක. 'පියාණෙනි, මොවුන්ට කමා වුව මැනව' යැයි යාච්ඤා කරමින්, මනුෂ්‍ය වර්ගයාගේ ගැළවීම උදෙසා 'සියල්ල නිම විය' කියා ප්‍රකාශ කළ සේක.",
            historicalNoteEn = "Historical Context: Golgotha ('Place of a Skull') lay outside Jerusalem's city walls along a public road, where Roman crucifixions were carried out.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "resurrection_empty_tomb",
            categoryId = "resurrection",
            titleEn = "The Empty Tomb and Risen Lord",
            titleSi = "හිස් සොහොන් ගෙය සහ උත්ථානය",
            primaryScripture = ScriptureRefRange(40, 28, 1, 8),
            importantVerses = listOf(
                ScriptureRefRange(40, 28, 6, 6),
                ScriptureRefRange(43, 11, 25, 25)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(43, 20, 11, 18),
                ScriptureRefRange(46, 15, 3, 6)
            ),
            englishExplanation = "Early on the first day of the week, women arriving at the tomb found the stone rolled away and heard the angel's announcement: 'He is not here: for he is risen.' Jesus appeared alive to His followers, sealing the hope of eternal life.",
            sinhalaExplanation = "සතියේ පළමු දින උදෑසන සොහොන් ගෙය වෙත පැමිණි ස්ත්‍රීන් දුටුවේ ගල පෙරළා තිබූ බවයි. 'උන්වහන්සේ මෙහි නැත; උන්වහන්සේ නැඟිට සිටින සේක' යන දේවදූත පණිවිඩයෙන් ඇදහිල්ලේ ජයග්‍රහණය ප්‍රකාශ විය.",
            historicalNoteEn = "Historical Note: All four Gospels highlight women—such as Mary Magdalene—as the very first witnesses to the empty tomb and the risen Christ.",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "ascension_mount_olives",
            categoryId = "ascension",
            titleEn = "The Great Commission and Ascension",
            titleSi = "මහා මෙහෙවර සහ ස්වර්ගාරෝහණය",
            primaryScripture = ScriptureRefRange(44, 1, 8, 11),
            importantVerses = listOf(
                ScriptureRefRange(44, 1, 8, 8),
                ScriptureRefRange(40, 28, 19, 20)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(42, 24, 50, 53),
                ScriptureRefRange(41, 16, 19, 19)
            ),
            englishExplanation = "Forty days after His resurrection, Jesus promised the power of the Holy Spirit so His followers would be witnesses to the ends of the earth. Before their eyes, He was lifted up into heaven on a cloud.",
            sinhalaExplanation = "උත්ථානයෙන් දින හතළිහකට පසු, ශුද්ධාත්මයාණන්ගේ බලය ලබා ලොව සතර දිග සාක්ෂිකරුවන් වන ලෙස පොරොන්දු දී, ගෝලයන් බලා සිටියදීම ජේසුස් වහන්සේ වලාකුළකින් ස්වර්ගයට ඔසවා ගනු ලැබූ සේක.",
            historicalNoteEn = "Geographical Note: Luke records that the Ascension took place near Bethany on the Mount of Olives (Luke 24:50; Acts 1:12).",
            sinhalaNoteEnPlaceholder = Unit
        ),
        JesusStory(
            id = "second_coming_promise",
            categoryId = "second_coming",
            titleEn = "The Promise of Christ's Second Coming",
            titleSi = "ක්‍රිස්තුස් වහන්සේගේ දෙවන පැමිණීම",
            primaryScripture = ScriptureRefRange(43, 14, 1, 3),
            importantVerses = listOf(
                ScriptureRefRange(43, 14, 3, 3),
                ScriptureRefRange(40, 24, 30, 30),
                ScriptureRefRange(66, 22, 12, 13)
            ),
            relatedReferences = listOf(
                ScriptureRefRange(40, 24, 36, 44),
                ScriptureRefRange(52, 4, 16, 17),
                ScriptureRefRange(44, 1, 11, 11)
            ),
            englishExplanation = "Jesus comforted His disciples with the assurance that He is preparing a place for them and will come again to receive His own. Scripture teaches believers to live watchfully in hope, love, and faithfulness until His glorious return.",
            sinhalaExplanation = "තම ගෝලයන් සඳහා ස්ථානයක් සූදානම් කර නැවත පැමිණ ඔවුන්ව තමන් වෙතට ගන්නා බව ජේසුස් වහන්සේ පොරොන්දු වූ සේක. උන්වහන්සේගේ මහිමාන්විත දෙවන පැමිණීම බලාපොරොත්තුවෙන් ඇදහිල්ලෙන් ජීවත් වීමට බයිබලය උගන්වයි.",
            historicalNoteEn = "Biblical Teaching: While Scripture states that no person knows the day or hour (Matthew 24:36), the New Testament consistently points to Christ's visible, joyful return as the church's blessed hope.",
            sinhalaNoteEnPlaceholder = Unit
        )
    )

    val wordsOfJesusTopics: List<WordsOfJesusTopic> = listOf(
        WordsOfJesusTopic(
            id = "love",
            titleEn = "Love",
            titleSi = "ප්‍රේමය",
            verses = listOf(
                ScriptureRefRange(43, 13, 34, 34),
                ScriptureRefRange(43, 15, 12, 13),
                ScriptureRefRange(40, 5, 44, 44)
            )
        ),
        WordsOfJesusTopic(
            id = "forgiveness",
            titleEn = "Forgiveness",
            titleSi = "සමාව දීම",
            verses = listOf(
                ScriptureRefRange(40, 6, 14, 15),
                ScriptureRefRange(42, 23, 34, 34),
                ScriptureRefRange(40, 18, 21, 22)
            )
        ),
        WordsOfJesusTopic(
            id = "faith",
            titleEn = "Faith",
            titleSi = "ඇදහිල්ල",
            verses = listOf(
                ScriptureRefRange(41, 11, 22, 24),
                ScriptureRefRange(40, 17, 20, 20),
                ScriptureRefRange(41, 9, 23, 23)
            )
        ),
        WordsOfJesusTopic(
            id = "prayer",
            titleEn = "Prayer",
            titleSi = "යාච්ඤාව",
            verses = listOf(
                ScriptureRefRange(40, 7, 7, 8),
                ScriptureRefRange(40, 6, 6, 6),
                ScriptureRefRange(43, 14, 13, 14)
            )
        ),
        WordsOfJesusTopic(
            id = "peace",
            titleEn = "Peace",
            titleSi = "සමාදානය",
            verses = listOf(
                ScriptureRefRange(43, 14, 27, 27),
                ScriptureRefRange(43, 16, 33, 33),
                ScriptureRefRange(40, 5, 9, 9)
            )
        ),
        WordsOfJesusTopic(
            id = "hope",
            titleEn = "Hope",
            titleSi = "බලාපොරොත්තුව",
            verses = listOf(
                ScriptureRefRange(43, 14, 1, 3),
                ScriptureRefRange(40, 11, 28, 30),
                ScriptureRefRange(43, 16, 22, 22)
            )
        ),
        WordsOfJesusTopic(
            id = "compassion",
            titleEn = "Compassion",
            titleSi = "දයානුකම්පාව",
            verses = listOf(
                ScriptureRefRange(40, 25, 40, 40),
                ScriptureRefRange(42, 6, 36, 36),
                ScriptureRefRange(40, 9, 36, 36)
            )
        ),
        WordsOfJesusTopic(
            id = "eternal_life",
            titleEn = "Eternal Life",
            titleSi = "සදාකාල ජීවනය",
            verses = listOf(
                ScriptureRefRange(43, 3, 16, 16),
                ScriptureRefRange(43, 11, 25, 26),
                ScriptureRefRange(43, 10, 27, 28)
            )
        )
    )

    fun storiesForCategory(categoryId: String): List<JesusStory> =
        stories.filter { it.categoryId == categoryId }

    fun storyById(storyId: String): JesusStory? =
        stories.firstOrNull { it.id == storyId }
}

private fun JesusStory(
    id: String,
    categoryId: String,
    titleEn: String,
    titleSi: String,
    primaryScripture: ScriptureRefRange,
    importantVerses: List<ScriptureRefRange>,
    relatedReferences: List<ScriptureRefRange>,
    englishExplanation: String,
    sinhalaExplanation: String,
    historicalNoteEn: String,
    @Suppress("UNUSED_PARAMETER") sinhalaNoteEnPlaceholder: Unit
): JesusStory = JesusStory(
    id = id,
    categoryId = categoryId,
    titleEn = titleEn,
    titleSi = titleSi,
    primaryScripture = primaryScripture,
    importantVerses = importantVerses,
    relatedReferences = relatedReferences,
    englishExplanation = englishExplanation,
    sinhalaExplanation = sinhalaExplanation,
    historicalNoteEn = historicalNoteEn,
    historicalNoteSi = historicalNoteForSinhala(id)
)

private fun historicalNoteForSinhala(id: String): String = when (id) {
    "birth_bethlehem" -> "ඓතිහාසික පසුබිම: බෙත්ලෙහෙම ජෙරුසලමට දකුණින් සැතපුම් 5ක් පමණ දුරින් පිහිටි දාවිත් රජුගේ නගරය වූ අතර මීකා 5:2 අනාගතවාක්‍යය ඉටු කළේය."
    "birth_magi" -> "ඓතිහාසික හා දේවධර්මීය සටහන: රන් රජකමද, කට්ටකුමංජල් දේවත්වයද, සුවඳලාලු උන්වහන්සේගේ මරණය හා භූමදානයද සංකේතවත් කළ බව මුල් කිතුනු ලේඛකයෝ සඳහන් කළහ."
    "childhood_temple" -> "ඓතිහාසික පසුබිම: පළමු සියවසේ යුදෙව් සම්ප්‍රදාය අනුව වයස අවුරුදු 12 යනු වැඩිහිටි ආගමික වගකීම් සහ ශුද්ධ ලියවිලි අධ්‍යයනය සඳහා සූදානම් වීමේ වයසයි."
    "teachings_beatitudes" -> "ඓතිහාසික පසුබිම: සම්ප්‍රදායිකව මෙම දේශනාව කපර්නහුමට ආසන්න ගලීල මුහුදට ඉහළින් පිහිටි කඳු බෑවුමක සිදු වූ බව සැලකේ."
    "teachings_commandment" -> "බයිබල් පසුබිම: ජේසුස් වහන්සේ ද්විතීය කථාව 6:5 සහ ලෙවී කථාව 19:18 එක්කොට මුළු ව්‍යවස්ථාවේ සාරාංශය ප්‍රේමය බව පෙන්වා දුන් සේක."
    "miracles_five_thousand" -> "ඓතිහාසික පසුබිම: යව රොටි සාමාන්‍ය ජනයාගේ එදිනෙදා ආහාරය විය. උත්ථානයට අමතරව සුවිශේෂ හතරේම වාර්තා වන එකම හාස්කම මෙයයි."
    "miracles_storm" -> "භූගෝලීය සටහන: මුහුදු මට්ටමේ සිට අඩි 700ක් පමණ පහළින් පිහිටි ගලීල මුහුදේ කඳු අතරින් හදිසි දරුණු සුළං හටගැනීම සාමාන්‍ය සිදුවීමකි."
    "parables_samaritan" -> "ඓතිහාසික පසුබිම: ජෙරුසලමේ සිට ජෙරිකෝව දක්වා පහළට යන සැතපුම් 17ක මාවත සොරුන් බහුල පාළු ප්‍රදේශයක් විය."
    "parables_prodigal" -> "සංස්කෘතික පසුබිම: පුරාණ පෙරදිග සමාජයේ වැඩිහිටි පියෙකු ප්‍රසිද්ධියේ දුව යාම පියාගේ අසීමිත ප්‍රේමය හා කරුණාව පෙන්වන විශේෂ ලකුණකි."
    "disciples_calling" -> "ඓතිහාසික පසුබිම: සාමාන්‍යයෙන් ගෝලයන් ගුරුවරුන් තෝරා ගත්තද, ජේසුස් වහන්සේ තම ගෝලයන් දොළොස්දෙනා පෞද්ගලිකව කැඳවා තෝරා ගත් සේක."
    "crucifixion_calvary" -> "ඓතිහාසික පසුබිම: ගොල්ගොතා ('හිස්කබලේ ස්ථානය') ජෙරුසලම් නගර පවුරෙන් පිටත ප්‍රධාන මාවතක් අසල පිහිටා තිබුණි."
    "resurrection_empty_tomb" -> "ඓතිහාසික සටහන: සුවිශේෂ හතරම මග්දලාහි මරියා ඇතුළු ස්ත්‍රීන් හිස් සොහොන් ගෙය සහ උත්ථාන වූ ක්‍රිස්තුස් වහන්සේගේ පළමු සාක්ෂිකාරියන් ලෙස වාර්තා කරයි."
    "ascension_mount_olives" -> "භූගෝලීය සටහන: ස්වර්ගාරෝහණය බෙතානිය අසල ඔලීව කන්දේදී සිදු වූ බව ලූක් වාර්තා කරයි (ලූක් 24:50; ක්‍රියා 1:12)."
    "second_coming_promise" -> "බයිබල් ඉගැන්වීම: ඒ දවස හෝ පැය කිසිවෙකු නොදන්නා නමුත් (මතෙව් 24:36), ක්‍රිස්තුස් වහන්සේගේ මහිමාන්විත පැමිණීම ඇදහිලිවන්තයන්ගේ ස්ථිර බලාපොරොත්තුවයි."
    else -> ""
}
