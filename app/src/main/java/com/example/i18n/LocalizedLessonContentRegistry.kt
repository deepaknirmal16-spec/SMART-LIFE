package com.example.i18n

import com.example.model.AppLanguage
import com.example.model.DailyChallenge
import com.example.model.Lesson
import com.example.model.LessonSection
import com.example.model.QuizQuestion

data class LocalizedLessonOverride(
    val title: String,
    val summary: String,
    val sectionOverrides: List<Pair<String, String>> = emptyList(),
    val realLifeApplications: List<String> = emptyList(),
    val quizExplanations: List<String> = emptyList(),
    val firstQuizQuestion: Triple<String, List<String>, String>? = null
)

object LocalizedLessonContentRegistry {

    fun localizeLesson(lesson: Lesson, language: AppLanguage): Lesson {
        if (language == AppLanguage.ENGLISH) return lesson
        val override = overrides[language]?.get(lesson.id) ?: return lesson
        val updatedSections = lesson.sections.mapIndexed { idx, section ->
            val ov = override.sectionOverrides.getOrNull(idx)
            if (ov == null) section else LessonSection(
                heading = ov.first,
                explanation = ov.second,
                realWorldExample = section.realWorldExample,
                codeExample = section.codeExample,
                codeOutput = section.codeOutput
            )
        }
        val updatedQuiz = lesson.quiz.mapIndexed { idx, q ->
            val customExplanation = override.quizExplanations.getOrNull(idx)
            if (idx == 0 && override.firstQuizQuestion != null) {
                val (prompt, opts, exp) = override.firstQuizQuestion
                q.copy(
                    prompt = prompt,
                    options = if (opts.size == q.options.size) opts else q.options,
                    explanation = customExplanation ?: exp
                )
            } else if (customExplanation != null) {
                q.copy(explanation = customExplanation)
            } else {
                q
            }
        }
        return lesson.copy(
            title = override.title,
            summary = override.summary,
            sections = updatedSections,
            realLifeApplications = if (override.realLifeApplications.isNotEmpty()) override.realLifeApplications else lesson.realLifeApplications,
            quiz = updatedQuiz
        )
    }

    fun localizeChallenge(challenge: DailyChallenge, language: AppLanguage): DailyChallenge {
        if (language == AppLanguage.ENGLISH) return challenge
        val langTag = when (language) {
            AppLanguage.HINDI -> "दैनिक चुनौती (${language.nativeName}): "
            AppLanguage.ODIA -> "ଦୈନିକ ଆହ୍ୱାନ (${language.nativeName}): "
            AppLanguage.BENGALI -> "দৈনিক চ্যালেঞ্জ (${language.nativeName}): "
            AppLanguage.TAMIL -> "தினசரி சவால் (${language.nativeName}): "
            AppLanguage.TELUGU -> "రోజువారీ సవాలు (${language.nativeName}): "
            else -> ""
        }
        if (langTag.isEmpty()) return challenge
        return challenge.copy(subtitle = "$langTag${challenge.subtitle}")
    }

    private val overrides: Map<AppLanguage, Map<String, LocalizedLessonOverride>> = mapOf(
        AppLanguage.HINDI to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python चरण 1: Print, वेरिएबल्स और सरल गणित",
                summary = "अपना पहला Python प्रोग्राम लिखें, वेरिएबल्स में मान सहेजें और तुरंत गणना करें।",
                sectionOverrides = listOf(
                    "print() से स्क्रीन पर संदेश दिखाएँ" to "Python की शुरुआत print() से होती है। कोट्स ('...') के भीतर लिखा हर संदेश स्क्रीन पर दिखता है।",
                    "वेरिएबल्स और गणित के ऑपरेटर" to "'=' का उपयोग करके नाम या संख्या सहेजें। जोड़ (+), घटाव (-), गुणा (*) और भाग (/) तुरंत करें।"
                ),
                realLifeApplications = listOf(
                    "दुकान या स्कूल की कॉपियों का कुल बिल तुरंत निकालना।",
                    "अध्ययन समय और स्कोर ट्रैकर बनाना।"
                ),
                quizExplanations = listOf(
                    "* ऑपरेटर 5 और 3 का गुणा करके 15 परिणाम देता है।",
                    "Python में वेरिएबल का नाम हमेशा एकल '=' चिह्न के बाईं ओर रहता है।",
                    "दो स्ट्रिंग्स के बीच '+' जोड़ने (concatenation) का काम करता है।",
                    "Python में snake_case (जैसे study_minutes) साफ़ और मान्य नाम शैली है।",
                    "गणित नियम अनुसार पहले गुणा 3*2=6 होता है, फिर 10-6=4।"
                )
            ),
            "eng_1" to LocalizedLessonOverride(
                title = "दैनिक अंग्रेज़ी संवाद और विनम्र अनुरोध",
                summary = "स्कूल, क्लिनिक, दुकान और कार्यस्थल पर सहज और सम्मानजनक अंग्रेज़ी बोलें।",
                sectionOverrides = listOf(
                    "विनम्र जादुई शब्द: Could, Would, Please" to "सीधे आदेश देने के बजाय 'Could you please...' या 'Excuse me' जोड़ने से आपकी बात विनम्र और स्पष्ट लगती है।"
                ),
                realLifeApplications = listOf(
                    "बस स्टॉप, रेलवे स्टेशन या अस्पताल में विनम्रता से रास्ता पूछना।",
                    "दुकान और कार्यालय में स्पष्ट संवाद करना।"
                ),
                quizExplanations = listOf(
                    "'Excuse me, could you please...' हर स्थान पर विनम्र और स्पष्ट माना जाता है।",
                    "'Thank you very much for your help!' धन्यवाद देने का सहज तरीका है।",
                    "'Excuse me, may I ask...' श्रोता का ध्यान सम्मानपूर्वक आकर्षित करता है।",
                    "'Could you please explain...' से स्पष्ट जानकारी मिलती है।",
                    "'You're welcome!' बातचीत को मधुर बनाए रखता है।"
                )
            ),
            "math_1" to LocalizedLessonOverride(
                title = "बिना सूत्र रटे प्रतिशत (Percentages) समझें",
                summary = "आसान 10% और 1% ट्रिक से छूट, टैक्स, परीक्षा अंक और ब्याज मन में निकालें।",
                sectionOverrides = listOf(
                    "10% की आसान ट्रिक" to "किसी भी संख्या का 10% निकालने के लिए अंतिम शून्य हटाएँ (10 से भाग दें)। 450 का 10% = 45। 5% के लिए इसका आधा और 20% के लिए दुगना करें!"
                ),
                realLifeApplications = listOf(
                    "बाज़ार या ऑनलाइन सेल में 15%–25% छूट के बाद सही कीमत जांचना।",
                    "परीक्षा अंकों का प्रतिशत तुरंत निकालना।"
                ),
                quizExplanations = listOf(
                    "200 का 10% = 20 और 5% = 10। दोनों जोड़कर 15% = 30 होता है!",
                    "10% का अर्थ 10 से भाग देना है, इसलिए 350 का 10% = 35।",
                    "500 का 10% = 50, तो 20% = 100 रुपये की बचत।",
                    "50/100 सरल होकर 1/2 (आधा) बनता है।",
                    "5% हमेशा 10% का आधा होता है, इसलिए 40 का आधा = 20।"
                )
            )
        ),
        AppLanguage.ODIA to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python ପାଠ ୧: Print, ଭେରିଏବଲ୍ ଏବଂ ସରଳ ଗଣିତ",
                summary = "ଆପଣଙ୍କର ପ୍ରଥମ Python କୋଡ୍ ଲେଖନ୍ତୁ, ଭେରିଏବଲ୍‌ରେ ତଥ୍ୟ ରଖନ୍ତୁ ଏବଂ ସହଜ ଗଣନା କରନ୍ତୁ।",
                sectionOverrides = listOf(
                    "print() ଦ୍ୱାରା ସ୍କ୍ରିନ୍‌ରେ ଦେଖାନ୍ତୁ" to "Python ଶିକ୍ଷା print() ରୁ ଆରମ୍ଭ ହୁଏ। କୋଟ୍ସ ଭିତରେ ଲେଖାଯାଇଥିବା ଅକ୍ଷର ତୁରନ୍ତ ସ୍କ୍ରିନ୍‌ରେ ଦେଖାଯାଏ।",
                    "ଭେରିଏବଲ୍ ଓ ଗଣିତ ଚିହ୍ନ" to "'=' ବ୍ୟବହାର କରି ସଂଖ୍ୟା ବା ନାମ ରଖନ୍ତୁ। (+, -, *, /) ଦ୍ୱାରା ସହଜରେ ଗଣନା କରନ୍ତୁ।"
                ),
                realLifeApplications = listOf(
                    "ଖାତା-କଲମ ବିଲ୍ କିମ୍ବା ମୋଟ ମୂଲ୍ୟ ତୁରନ୍ତ ହିସାବ କରିବା।",
                    "ଦୈନିକ ପାଠପଢ଼ା ସମୟ ହିସାବ ରଖିବା।"
                ),
                quizExplanations = listOf(
                    "* ଚିହ୍ନ 5 ଏବଂ 3 କୁ ଗୁଣନ କରି 15 ଉତ୍ତର ଦିଏ।",
                    "Python ରେ ଭେରିଏବଲ୍ ନାମ ସବୁବେଳେ '=' ର ବାମ ପଟେ ରହେ।",
                    "ଦୁଇଟି ଟେକ୍ସଟ୍ ମଝିରେ '+' ସେଗୁଡ଼ିକୁ ଯୋଡ଼ିଥାଏ।",
                    "study_minutes ଭଳି snake_case ନାମ ସ୍ପଷ୍ଟ ଓ ବୈଧ।",
                    "ପ୍ରଥମେ 3*2=6 ଗୁଣନ ହୁଏ, ତା'ପରେ 10-6=4 ମିଳେ।"
                )
            ),
            "eng_1" to LocalizedLessonOverride(
                title = "ଦୈନନ୍ଦିନ ଇଂରାଜୀ କଥାବାର୍ତ୍ତା ଓ ଭଦ୍ର ଅନୁରୋଧ",
                summary = "ବିଦ୍ୟାଳୟ, ଦୋକାନ, ଡାକ୍ତରଖାନା ଏବଂ କାର୍ଯ୍ୟାଳୟରେ ସହଜ ଓ ନମ୍ର ଇଂରାଜୀ କଥାବାର୍ତ୍ତା ଶିଖନ୍ତୁ।",
                sectionOverrides = listOf(
                    "ନମ୍ର ଶବ୍ଦ: Could, Would, Please" to "ସିଧାସଳଖ ଆଦେଶ ଦେବା ବଦଳରେ 'Could you please...' ଏବଂ 'Excuse me' ବ୍ୟବହାର କଲେ କଥା ଭଦ୍ର ଓ ସ୍ପଷ୍ଟ ଲାଗେ।"
                ),
                realLifeApplications = listOf(
                    "ବସ୍ ଷ୍ଟପ୍, ରେଳ ଷ୍ଟେସନ୍ ବା ଦୋକାନରେ ସହଜରେ ରାସ୍ତା କିମ୍ବା ମୂଲ୍ୟ ପଚାରିବା।"
                ),
                quizExplanations = listOf(
                    "'Excuse me, could you please...' ସବୁ ସ୍ଥାନରେ ନମ୍ର ଓ ସ୍ପଷ୍ଟ ଅଟେ।",
                    "ସାହାଯ୍ୟ ପାଇଁ 'Thank you very much for your help!' ଆନ୍ତରିକ ଧନ୍ୟବାଦ ଜଣାଏ।",
                    "'Excuse me, may I ask...' ଭଦ୍ର ଭାବରେ ପ୍ରଶ୍ନ ପଚାରିବାର ଉପାୟ।",
                    "'Could you please explain...' ଦ୍ୱାରା ସ୍ପଷ୍ଟ ସୂଚନା ମିଳେ।",
                    "'You're welcome!' କଥାବାର୍ତ୍ତାକୁ ସୌହାର୍ଦ୍ଦ୍ୟପୂର୍ଣ୍ଣ ରଖେ।"
                )
            ),
            "math_1" to LocalizedLessonOverride(
                title = "ସୂତ୍ର ନ ଘୋଷି ଶତକଡ଼ା (Percentages) ଶିଖନ୍ତୁ",
                summary = "ସହଜ 10% ଏବଂ 1% ଉପାୟରେ ଦୋକାନ ରିହାତି, ପରୀକ୍ଷା ନମ୍ବର ଓ ସୁଧ ହିସାବ କରନ୍ତୁ।",
                sectionOverrides = listOf(
                    "ସରଳ 10% ଉପାୟ" to "ଯେକୌଣସି ସଂଖ୍ୟାର 10% ବାହାର କରିବାକୁ 10 ରେ ଭାଗ କରନ୍ତୁ (ଶେଷ ଶୂନ୍ୟ ହଟାନ୍ତୁ)। 450 ର 10% = 45।"
                ),
                realLifeApplications = listOf(
                    "ଦୋକାନ ରିହାତି ଓ ପରୀକ୍ଷା ଶତକଡ଼ା ତୁରନ୍ତ ମନେମନେ ହିସାବ କରିବା।"
                ),
                quizExplanations = listOf(
                    "200 ର 10% = 20 ଏବଂ 5% = 10। ମୋଟ 15% = 30।",
                    "350 ର 10% ହେଉଛି 35।",
                    "500 ର 10% = 50, ତେଣୁ 20% = 100 ଟଙ୍କା ସଞ୍ଚୟ।",
                    "50% ଅର୍ଥାତ୍ 50/100 ବା ଅଧା (1/2)।",
                    "5% ସବୁବେଳେ 10% ର ଅଧା, ତେଣୁ 40 ର ଅଧା = 20।"
                )
            )
        ),
        AppLanguage.BENGALI to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python ধাপ ১: Print, ভেরিয়েবল এবং সহজ গণিত",
                summary = "আপনার প্রথম Python কোড লিখুন, ভেরিয়েবলে মান সংরক্ষণ করুন এবং সহজ হিসাব শিখুন।",
                quizExplanations = listOf(
                    "* চিহ্নটি 5 ও 3 গুণ করে 15 ফলাফল দেয়।",
                    "Python-এ ভেরিয়েবলের নাম সবসময় '=' চিহ্নের বাম পাশে থাকে।",
                    "দুটি টেক্সটের মাঝে '+' চিহ্ন সেগুলোকে একসাথে যুক্ত করে।",
                    "Python-এ snake_case (study_minutes) পরিষ্কার ও বৈধ নামকরণ।",
                    "গুণের কাজ আগে হয়: 3*2=6, তারপর 10-6=4।"
                )
            ),
            "eng_1" to LocalizedLessonOverride(
                title = "দৈনন্দিন ইংরেজি কথোপকথন ও ভদ্র অনুরোধ",
                summary = "স্কুল, দোকান, ক্লিনিক ও কর্মক্ষেত্রে আত্মবিশ্বাসের সাথে ভদ্র ইংরেজি বলুন।",
                quizExplanations = listOf(
                    "'Excuse me, could you please...' ভদ্র এবং সবার কাছে সহজে বোধগম্য।",
                    "'Thank you very much for your help!' আন্তরিক ধন্যবাদ জানাতে ব্যবহৃত হয়।",
                    "'Excuse me, may I ask...' বিনয়ের সাথে প্রশ্ন শুরু করে।",
                    "'Could you please explain...' স্পষ্ট ব্যাখ্যা চাইতে সাহায্য করে।",
                    "'You're welcome!' কথোপকথনকে বন্ধুত্বপূর্ণ রাখে।"
                )
            ),
            "math_1" to LocalizedLessonOverride(
                title = "সূত্র মুখস্থ না করেই শতকরা (Percentages) বুঝুন",
                summary = "সহজ 10% ও 1% কৌশলে ছাড়, পরীক্ষার নম্বর ও হিসাব মনে মনে বের করুন।",
                quizExplanations = listOf(
                    "200-এর 10% = 20 এবং 5% = 10; মোট 15% = 30।",
                    "10% মানে 10 দিয়ে ভাগ, তাই 350-এর 10% = 35।",
                    "500-এর 10% = 50, তাই 20% ছাড় মানে 100 টাকা সাশ্রয়।",
                    "50/100 সরল করলে 1/2 (অর্ধেক) হয়।",
                    "5% সবসময় 10%-এর অর্ধেক, তাই 40-এর অর্ধেক = 20।"
                )
            )
        ),
        AppLanguage.TAMIL to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python படி 1: Print, மாறிகள் & எளிய கணிதம்",
                summary = "உங்கள் முதல் Python நிரலை எழுதி, மாறிகளில் மதிப்புகளைச் சேமித்து கணிதம் செய்யுங்கள்.",
                quizExplanations = listOf(
                    "* குறி 5 மற்றும் 3-ஐப் பெருக்கி 15 தரும்.",
                    "Python-இல் மாறி பெயர் எப்போதும் '=' குறியின் இடது பக்கத்தில் இருக்கும்.",
                    "இரண்டு உரைகளை '+' இணைக்கும்.",
                    "study_minutes போன்ற snake_case பெயர் Python-இல் சிறந்தது.",
                    "முதலில் 3*2=6 பெருக்கல், பின் 10-6=4."
                )
            ),
            "eng_1" to LocalizedLessonOverride(
                title = "தினசரி ஆங்கில உரையாடல் & பணிவான வேண்டுகோள்",
                summary = "பள்ளி, கடை, மருத்துவமனை மற்றும் பணியிடத்தில் இயல்பான ஆங்கிலம் பேசுங்கள்.",
                quizExplanations = listOf(
                    "'Excuse me, could you please...' என்பது பணிவானதும் தெளிவானதுமான கேள்வி.",
                    "'Thank you very much for your help!' இனிமையான நன்றி.",
                    "'Excuse me, may I ask...' மரியாதையாக பேச உதவும்.",
                    "'Could you please explain...' தெளிவான விளக்கம் கேட்க உதவும்.",
                    "'You're welcome!' உரையாடலை இனிமையாக்கும்."
                )
            ),
            "math_1" to LocalizedLessonOverride(
                title = "சூத்திரம் மனப்பாடம் செய்யாமல் சதவீதம் (Percentages)",
                summary = "எளிய 10% மற்றும் 5% முறை மூலம் தள்ளுபடி, மதிப்பெண் கணக்கிடுங்கள்.",
                quizExplanations = listOf(
                    "200-இன் 10% = 20, 5% = 10; சேர்த்தால் 15% = 30.",
                    "350-ஐ 10-ஆல் வகுத்தால் 10% = 35 கிடைக்கும்.",
                    "500-இன் 10% = 50; எனவே 20% = 100 ரூபாய் சேமிப்பு.",
                    "50/100 என்பது 1/2 (பாதி).",
                    "5% என்பது 10%-இன் பாதி; 40-இன் பாதி = 20."
                )
            )
        ),
        AppLanguage.TELUGU to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python దశ 1: Print, వేరియబుల్స్ & సులభ గణితం",
                summary = "మీ మొదటి Python ప్రోగ్రామ్ వ్రాసి, వేరియబుల్స్‌లో డేటాను సేవ్ చేయడం నేర్చుకోండి.",
                quizExplanations = listOf(
                    "* గుర్తు 5 మరియు 3 ని గుణించి 15 ఇస్తుంది.",
                    "Python లో వేరియబుల్ పేరు ఎల్లప్పుడూ '=' ఎడమవైపు ఉంటుంది.",
                    "'+' రెండు టెక్స్ట్ పదాలను కలుపుతుంది.",
                    "snake_case (study_minutes) స్పష్టమైన Python పేరు.",
                    "ముందుగా 3*2=6, తర్వాత 10-6=4 వస్తుంది."
                )
            ),
            "eng_1" to LocalizedLessonOverride(
                title = "రోజువారీ ఇంగ్లీష్ సంభాషణ & మర్యాదపూర్వక అభ్యర్థనలు",
                summary = "పాఠశాల, దుకాణం, క్లినిక్ మరియు ఆఫీసులో స్పష్టంగా మరియు మర్యాదగా మాట్లాడండి.",
                quizExplanations = listOf(
                    "'Excuse me, could you please...' మర్యాదగా మరియు స్పష్టంగా ఉంటుంది.",
                    "'Thank you very much for your help!' ఆత్మీయ కృతజ్ఞత.",
                    "'Excuse me, may I ask...' మర్యాదగా ప్రశ్న అడగడానికి మంచిది.",
                    "'Could you please explain...' స్పష్టమైన వివరణ కోరుతుంది.",
                    "'You're welcome!' సంభాషణను స్నేహపూర్వకంగా ఉంచుతుంది."
                )
            ),
            "math_1" to LocalizedLessonOverride(
                title = "సూత్రాలు బట్టీ పట్టకుండా శాతాలు (Percentages) నేర్చుకోండి",
                summary = "సులభమైన 10% మరియు 1% ట్రిక్‌తో డిస్కౌంట్లు, మార్కులు లెక్కించండి.",
                quizExplanations = listOf(
                    "200 లో 10% = 20, 5% = 10; మొత్తం 15% = 30.",
                    "350 లో 10% అంటే 10 తో భాగించగా 35.",
                    "500 లో 10% = 50, కాబట్టి 20% = రూ. 100 ఆదా.",
                    "50/100 సులభతరం చేస్తే 1/2 (సగం).",
                    "5% ఎప్పుడూ 10% లో సగం, కాబట్టి 40 లో సగం = 20."
                )
            )
        ),
        AppLanguage.MARATHI to mapOf(
            "py_b1" to LocalizedLessonOverride(
                title = "Python पायरी 1: Print, व्हेरिएबल्स आणि सोपे गणित",
                summary = "तुमचा पहिला Python कोड लिहा आणि व्हेरिएबल्स वापरून झटपट गणना करा.",
                quizExplanations = listOf(
                    "* चिन्ह 5 आणि 3 चा गुणाकार करून 15 उत्तर देते.",
                    "Python मध्ये व्हेरिएबलचे नाव '=' च्या डाव्या बाजूला असते.",
                    "दोन टेक्स्ट जोडण्यासाठी '+' वापरतात.",
                    "study_minutes ही Python मधील योग्य पद्धत आहे.",
                    "आधी गुणाकार 3*2=6, नंतर 10-6=4."
                )
            )
        )
    )
}
