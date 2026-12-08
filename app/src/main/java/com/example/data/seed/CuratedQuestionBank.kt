package com.example.data.seed

import com.example.data.model.Category
import com.example.data.model.QuestionDifficulty
import com.example.data.model.QuestionItem

object CuratedQuestionBank {

    val builtInCategories: List<Category> = listOf(
        Category(
            id = "cricket_sports",
            name = "Cricket & Sports",
            subtitle = "Captains, legends, rivalries & stadium memories",
            iconKey = "sports_cricket",
            accentColorHex = 0xFF22D3EE
        ),
        Category(
            id = "bollywood",
            name = "Bollywood & Indian Cinema",
            subtitle = "Blockbusters, masala magic & regional gems",
            iconKey = "movie",
            accentColorHex = 0xFFFF6B2C
        ),
        Category(
            id = "hollywood",
            name = "Hollywood & Global Cinema",
            subtitle = "Cult classics, directors & iconic worlds",
            iconKey = "theaters",
            accentColorHex = 0xFF8B5CF6
        ),
        Category(
            id = "actors",
            name = "Actors & Actresses",
            subtitle = "Screen presence, craft & unforgettable roles",
            iconKey = "star",
            accentColorHex = 0xFFF59E0B
        ),
        Category(
            id = "music",
            name = "Music & Songs",
            subtitle = "Midnight playlists, voices & timeless tracks",
            iconKey = "music_note",
            accentColorHex = 0xFFEC4899
        ),
        Category(
            id = "politics",
            name = "Politics & Leaders",
            subtitle = "Leadership, governance & civic perspectives",
            iconKey = "account_balance",
            accentColorHex = 0xFF38BDF8
        ),
        Category(
            id = "social_media",
            name = "Social Media & Creators",
            subtitle = "Trends, internet culture & digital attention",
            iconKey = "campaign",
            accentColorHex = 0xFFA855F7
        ),
        Category(
            id = "relationships",
            name = "Relationships & Crushes",
            subtitle = "First impressions, loyalty & celebrity crushes",
            iconKey = "favorite",
            accentColorHex = 0xFFF43F5E
        ),
        Category(
            id = "personal_life",
            name = "Personal Life & Lifestyle",
            subtitle = "Dreams, habits, values & honest reflections",
            iconKey = "self_improvement",
            accentColorHex = 0xFF10B981
        ),
        Category(
            id = "tech_gaming",
            name = "Tech & Gaming",
            subtitle = "AI, consoles, gadgets & future worlds",
            iconKey = "sports_esports",
            accentColorHex = 0xFF6366F1
        ),
        Category(
            id = "history_opinion",
            name = "History & General Opinion",
            subtitle = "Turning points, ideas & everyday debates",
            iconKey = "history_edu",
            accentColorHex = 0xFFEAB308
        ),
        Category(
            id = "friendship",
            name = "Friendship & Personality",
            subtitle = "Inner circles, quirks & unspoken rules",
            iconKey = "diversity_3",
            accentColorHex = 0xFF14B8A6
        ),
        Category(
            id = "indian_culture",
            name = "Indian Culture",
            subtitle = "Festivals, food, traditions & modern roots",
            iconKey = "temple_hindu",
            accentColorHex = 0xFFFB923C
        ),
        Category(
            id = "controversial",
            name = "Thought-Provoking Takes",
            subtitle = "Unpopular opinions & fearless conversations",
            iconKey = "bolt",
            accentColorHex = 0xFFC084FC
        )
    )

    private fun q(
        id: String,
        catId: String,
        catName: String,
        text: String,
        diff: QuestionDifficulty
    ) = QuestionItem(
        id = id,
        categoryId = catId,
        categoryName = catName,
        text = text,
        difficulty = diff
    )

    val allQuestions: List<QuestionItem> = listOf(
        // 1. Cricket & Sports
        q("cr_q1", "cricket_sports", "Cricket & Sports", "Who is your all-time favourite Indian cricketer?", QuestionDifficulty.QUICK_FIRE),
        q("cr_q2", "cricket_sports", "Cricket & Sports", "MS Dhoni or Virat Kohli — and why?", QuestionDifficulty.QUICK_FIRE),
        q("cr_q3", "cricket_sports", "Cricket & Sports", "Who is the most underrated Indian cricketer in your view?", QuestionDifficulty.QUICK_FIRE),
        q("cr_q4", "cricket_sports", "Cricket & Sports", "Who is the best captain India has ever had?", QuestionDifficulty.QUICK_FIRE),
        q("cr_q5", "cricket_sports", "Cricket & Sports", "Name one cricketer you would love to have dinner with.", QuestionDifficulty.QUICK_FIRE),
        q("cr_q6", "cricket_sports", "Cricket & Sports", "Test cricket, ODI, or T20 — which format gives you the biggest rush?", QuestionDifficulty.QUICK_FIRE),
        q("cr_q7", "cricket_sports", "Cricket & Sports", "Which sporting moment gave you pure goosebumps?", QuestionDifficulty.QUICK_FIRE),
        q("cr_d1", "cricket_sports", "Cricket & Sports", "Has modern cricket become more about money and franchise leagues than raw passion?", QuestionDifficulty.DEEP_DIVE),
        q("cr_d2", "cricket_sports", "Cricket & Sports", "Who deserves more credit for India's cricketing success: the players, the coaches, or the system behind them?", QuestionDifficulty.DEEP_DIVE),
        q("cr_d3", "cricket_sports", "Cricket & Sports", "What separates a good captain from a truly legendary leader on the field?", QuestionDifficulty.DEEP_DIVE),
        q("cr_d4", "cricket_sports", "Cricket & Sports", "Is the IPL elevating Indian cricket globally or quietly affecting international cricket?", QuestionDifficulty.DEEP_DIVE),

        // 2. Bollywood & Indian Cinema
        q("bw_q1", "bollywood", "Bollywood & Indian Cinema", "Who is your favourite Bollywood actor right now?", QuestionDifficulty.QUICK_FIRE),
        q("bw_q2", "bollywood", "Bollywood & Indian Cinema", "Who is your favourite South Indian actor?", QuestionDifficulty.QUICK_FIRE),
        q("bw_q3", "bollywood", "Bollywood & Indian Cinema", "Name an Indian movie you can rewatch endlessly without getting bored.", QuestionDifficulty.QUICK_FIRE),
        q("bw_q4", "bollywood", "Bollywood & Indian Cinema", "Which Bollywood character feels most relatable to your real life?", QuestionDifficulty.QUICK_FIRE),
        q("bw_q5", "bollywood", "Bollywood & Indian Cinema", "One Indian film ending that stayed in your head for days?", QuestionDifficulty.QUICK_FIRE),
        q("bw_q6", "bollywood", "Bollywood & Indian Cinema", "Which remake should never have been made?", QuestionDifficulty.QUICK_FIRE),
        q("bw_d1", "bollywood", "Bollywood & Indian Cinema", "Which Indian film industry is taking the boldest creative risks today, and why?", QuestionDifficulty.DEEP_DIVE),
        q("bw_d2", "bollywood", "Bollywood & Indian Cinema", "Is the big-screen theatrical experience still irreplaceable, or has streaming changed how we feel cinema?", QuestionDifficulty.DEEP_DIVE),
        q("bw_d3", "bollywood", "Bollywood & Indian Cinema", "Why do some deeply original films flop in theatres while formula blockbusters soar?", QuestionDifficulty.DEEP_DIVE),
        q("bw_d4", "bollywood", "Bollywood & Indian Cinema", "Has background music and elevation replaced strong storytelling in modern Indian mass cinema?", QuestionDifficulty.DEEP_DIVE),

        // 3. Hollywood & Global Cinema
        q("hw_q1", "hollywood", "Hollywood & Global Cinema", "What is your all-time favourite Hollywood or international film?", QuestionDifficulty.QUICK_FIRE),
        q("hw_q2", "hollywood", "Hollywood & Global Cinema", "Christopher Nolan or Quentin Tarantino — whose filmography do you pick?", QuestionDifficulty.QUICK_FIRE),
        q("hw_q3", "hollywood", "Hollywood & Global Cinema", "Which movie soundtrack alone feels like a cinematic journey?", QuestionDifficulty.QUICK_FIRE),
        q("hw_q4", "hollywood", "Hollywood & Global Cinema", "Name a TV series finale that actually nailed the landing.", QuestionDifficulty.QUICK_FIRE),
        q("hw_q5", "hollywood", "Hollywood & Global Cinema", "One fictional movie universe you would happily live inside?", QuestionDifficulty.QUICK_FIRE),
        q("hw_d1", "hollywood", "Hollywood & Global Cinema", "Have superhero franchises raised the bar for spectacle or drained originality from big-budget cinema?", QuestionDifficulty.DEEP_DIVE),
        q("hw_d2", "hollywood", "Hollywood & Global Cinema", "What makes a villain genuinely unforgettable instead of just loud and evil?", QuestionDifficulty.DEEP_DIVE),
        q("hw_d3", "hollywood", "Hollywood & Global Cinema", "Does international cinema portray emotion more honestly than mainstream Hollywood?", QuestionDifficulty.DEEP_DIVE),

        // 4. Actors & Actresses
        q("ac_q1", "actors", "Actors & Actresses", "Who is the best actress in Indian cinema in your opinion?", QuestionDifficulty.QUICK_FIRE),
        q("ac_q2", "actors", "Actors & Actresses", "Name one actor whose movies you never miss, no matter the reviews.", QuestionDifficulty.QUICK_FIRE),
        q("ac_q3", "actors", "Actors & Actresses", "Who do you think is the most overrated actor right now?", QuestionDifficulty.QUICK_FIRE),
        q("ac_q4", "actors", "Actors & Actresses", "Which supporting actor often steals the entire movie?", QuestionDifficulty.QUICK_FIRE),
        q("ac_q5", "actors", "Actors & Actresses", "Which two actors have the best on-screen chemistry ever?", QuestionDifficulty.QUICK_FIRE),
        q("ac_d1", "actors", "Actors & Actresses", "Is true stardom built on acting talent, charisma, or carefully curated PR and fan following?", QuestionDifficulty.DEEP_DIVE),
        q("ac_d2", "actors", "Actors & Actresses", "Why do some extraordinary character actors never become mainstream superstars?", QuestionDifficulty.DEEP_DIVE),
        q("ac_d3", "actors", "Actors & Actresses", "Should actors stick to what audiences love them for or risk failing in wildly different roles?", QuestionDifficulty.DEEP_DIVE),

        // 5. Music & Songs
        q("mu_q1", "music", "Music & Songs", "What is your all-time favourite song?", QuestionDifficulty.QUICK_FIRE),
        q("mu_q2", "music", "Music & Songs", "Name one song you can play on loop for an entire road trip.", QuestionDifficulty.QUICK_FIRE),
        q("mu_q3", "music", "Music & Songs", "Who is your all-time favourite singer?", QuestionDifficulty.QUICK_FIRE),
        q("mu_q4", "music", "Music & Songs", "Who is the greatest music director or composer in your book?", QuestionDifficulty.QUICK_FIRE),
        q("mu_q5", "music", "Music & Songs", "Which single song instantly brings back old memories for you?", QuestionDifficulty.QUICK_FIRE),
        q("mu_q6", "music", "Music & Songs", "90s classics, 2000s indie/Bollywood, or today's hits — which era owns your playlist?", QuestionDifficulty.QUICK_FIRE),
        q("mu_d1", "music", "Music & Songs", "Why does music from our teenage years feel emotionally stronger than anything released later?", QuestionDifficulty.DEEP_DIVE),
        q("mu_d2", "music", "Music & Songs", "Are short-form reels ruining songs by reducing them to 15-second hooks, or helping new artists get discovered?", QuestionDifficulty.DEEP_DIVE),
        q("mu_d3", "music", "Music & Songs", "In a song, what hooks your soul first: the lyrics, the melody, or the voice?", QuestionDifficulty.DEEP_DIVE),

        // 6. Politics & Political Leaders (Neutral, open-ended)
        q("po_q1", "politics", "Politics & Leaders", "Which political leader do you admire most, and what quality stands out?", QuestionDifficulty.QUICK_FIRE),
        q("po_q2", "politics", "Politics & Leaders", "Who do you consider the most influential Indian Prime Minister in history?", QuestionDifficulty.QUICK_FIRE),
        q("po_q3", "politics", "Politics & Leaders", "Which leader across any party is the strongest communicator in your view?", QuestionDifficulty.QUICK_FIRE),
        q("po_q4", "politics", "Politics & Leaders", "Which political leader has the best public-speaking skills?", QuestionDifficulty.QUICK_FIRE),
        q("po_q5", "politics", "Politics & Leaders", "What is one political decision or policy moment you strongly remember?", QuestionDifficulty.QUICK_FIRE),
        q("po_d1", "politics", "Politics & Leaders", "What makes a politician genuinely trustworthy in an age of constant media spin?", QuestionDifficulty.DEEP_DIVE),
        q("po_d2", "politics", "Politics & Leaders", "Should political leaders be judged more by their long-term vision or measurable day-to-day performance?", QuestionDifficulty.DEEP_DIVE),
        q("po_d3", "politics", "Politics & Leaders", "Is social media improving political awareness among youth or amplifying polarization and misinformation?", QuestionDifficulty.DEEP_DIVE),
        q("po_d4", "politics", "Politics & Leaders", "What do you see as the single biggest opportunity or challenge facing Indian democracy today?", QuestionDifficulty.DEEP_DIVE),

        // 7. Social Media & Influencers
        q("sm_q1", "social_media", "Social Media & Creators", "Which content creator or YouTuber do you genuinely respect?", QuestionDifficulty.QUICK_FIRE),
        q("sm_q2", "social_media", "Social Media & Creators", "One social media trend you wish would disappear tomorrow?", QuestionDifficulty.QUICK_FIRE),
        q("sm_q3", "social_media", "Social Media & Creators", "If you had to delete every social app except one, which one survives?", QuestionDifficulty.QUICK_FIRE),
        q("sm_q4", "social_media", "Social Media & Creators", "What makes you instantly hit 'Follow' on someone new?", QuestionDifficulty.QUICK_FIRE),
        q("sm_q5", "social_media", "Social Media & Creators", "Podcasts or short-form reels — which teaches you more?", QuestionDifficulty.QUICK_FIRE),
        q("sm_d1", "social_media", "Social Media & Creators", "Has influencer culture made people more ambitious or quietly made everyday life feel inadequate?", QuestionDifficulty.DEEP_DIVE),
        q("sm_d2", "social_media", "Social Media & Creators", "Where is the line between authentic personal sharing online and performative living?", QuestionDifficulty.DEEP_DIVE),
        q("sm_d3", "social_media", "Social Media & Creators", "Could you take a complete 30-day break from social media without feeling disconnected?", QuestionDifficulty.DEEP_DIVE),

        // 8. Relationships & Celebrity Crushes
        q("re_q1", "relationships", "Relationships & Crushes", "Who was your first ever celebrity crush?", QuestionDifficulty.QUICK_FIRE),
        q("re_q2", "relationships", "Relationships & Crushes", "Who is your celebrity crush today?", QuestionDifficulty.QUICK_FIRE),
        q("re_q3", "relationships", "Relationships & Crushes", "What is one green flag in a person that instantly wins you over?", QuestionDifficulty.QUICK_FIRE),
        q("re_q4", "relationships", "Relationships & Crushes", "What is a subtle red flag you never ignore anymore?", QuestionDifficulty.QUICK_FIRE),
        q("re_q5", "relationships", "Relationships & Crushes", "Texting all day or one long late-night call?", QuestionDifficulty.QUICK_FIRE),
        q("re_d1", "relationships", "Relationships & Crushes", "Has modern dating culture made people more guarded, or just clearer about what they want?", QuestionDifficulty.DEEP_DIVE),
        q("re_d2", "relationships", "Relationships & Crushes", "What matters more in a long-term relationship: shared life goals or effortless daily chemistry?", QuestionDifficulty.DEEP_DIVE),
        q("re_d3", "relationships", "Relationships & Crushes", "What is the hardest lesson a past connection or heartbreak taught you about yourself?", QuestionDifficulty.DEEP_DIVE),

        // 9. Personal Life & Lifestyle
        q("pl_q1", "personal_life", "Personal Life & Lifestyle", "What is your biggest dream right now?", QuestionDifficulty.QUICK_FIRE),
        q("pl_q2", "personal_life", "Personal Life & Lifestyle", "What is one thing in life you regret — or wish you handled differently?", QuestionDifficulty.QUICK_FIRE),
        q("pl_q3", "personal_life", "Personal Life & Lifestyle", "Who is your biggest inspiration in real life?", QuestionDifficulty.QUICK_FIRE),
        q("pl_q4", "personal_life", "Personal Life & Lifestyle", "Name one person — living or from history — you would love to meet for an hour.", QuestionDifficulty.QUICK_FIRE),
        q("pl_q5", "personal_life", "Personal Life & Lifestyle", "What matters more to you right now: money or peace of mind?", QuestionDifficulty.QUICK_FIRE),
        q("pl_q6", "personal_life", "Personal Life & Lifestyle", "Early morning silence or 2 AM clarity — when are you most yourself?", QuestionDifficulty.QUICK_FIRE),
        q("pl_d1", "personal_life", "Personal Life & Lifestyle", "What is one strong belief you held firmly five years ago that you have completely changed as you grew older?", QuestionDifficulty.DEEP_DIVE),
        q("pl_d2", "personal_life", "Personal Life & Lifestyle", "What does genuine success look like to you — beyond job titles and bank balances?", QuestionDifficulty.DEEP_DIVE),
        q("pl_d3", "personal_life", "Personal Life & Lifestyle", "If you had to choose between a quiet, peaceful life and a relentlessly ambitious one, which would you pick and why?", QuestionDifficulty.DEEP_DIVE),
        q("pl_d4", "personal_life", "Personal Life & Lifestyle", "What is something society treats as completely normal that you quietly disagree with?", QuestionDifficulty.DEEP_DIVE),

        // 10. Tech & Gaming
        q("tg_q1", "tech_gaming", "Tech & Gaming", "What is the greatest video game you have ever played?", QuestionDifficulty.QUICK_FIRE),
        q("tg_q2", "tech_gaming", "Tech & Gaming", "PC, console, or mobile gaming — where is your loyalty?", QuestionDifficulty.QUICK_FIRE),
        q("tg_q3", "tech_gaming", "Tech & Gaming", "One piece of tech or gadget you cannot imagine your day without?", QuestionDifficulty.QUICK_FIRE),
        q("tg_q4", "tech_gaming", "Tech & Gaming", "Does AI excite you more or make you cautious?", QuestionDifficulty.QUICK_FIRE),
        q("tg_q5", "tech_gaming", "Tech & Gaming", "Single-player story mode or competitive multiplayer?", QuestionDifficulty.QUICK_FIRE),
        q("tg_d1", "tech_gaming", "Tech & Gaming", "As AI gets smarter at creative work, what human skill will become even more valuable?", QuestionDifficulty.DEEP_DIVE),
        q("tg_d2", "tech_gaming", "Tech & Gaming", "Are smartphones making us more capable or quietly stealing our ability to be bored and creative?", QuestionDifficulty.DEEP_DIVE),
        q("tg_d3", "tech_gaming", "Tech & Gaming", "Why do certain video games feel like true art while modern AAA releases sometimes feel soulless?", QuestionDifficulty.DEEP_DIVE),

        // 11. History & General Opinion
        q("ho_q1", "history_opinion", "History & General Opinion", "If you could witness one historical event live without changing it, which one?", QuestionDifficulty.QUICK_FIRE),
        q("ho_q2", "history_opinion", "History & General Opinion", "Which historical figure do you think is misunderstood by textbooks?", QuestionDifficulty.QUICK_FIRE),
        q("ho_q3", "history_opinion", "History & General Opinion", "One invention in human history that changed everything more than people realize?", QuestionDifficulty.QUICK_FIRE),
        q("ho_q4", "history_opinion", "History & General Opinion", "Would you rather travel 100 years into the past or 100 years into the future?", QuestionDifficulty.QUICK_FIRE),
        q("ho_d1", "history_opinion", "History & General Opinion", "Do humans truly learn from history, or do we just repeat the same patterns with better technology?", QuestionDifficulty.DEEP_DIVE),
        q("ho_d2", "history_opinion", "History & General Opinion", "How much of how we remember history depends on who gets to write the story?", QuestionDifficulty.DEEP_DIVE),
        q("ho_d3", "history_opinion", "History & General Opinion", "If future historians studied our decade from our phones alone, what would surprise them most?", QuestionDifficulty.DEEP_DIVE),

        // 12. Friendship & Personality
        q("fr_q1", "friendship", "Friendship & Personality", "Are you the planner, the chaotic one, or the listener in your friend group?", QuestionDifficulty.QUICK_FIRE),
        q("fr_q2", "friendship", "Friendship & Personality", "What is the best quality a close friend can have?", QuestionDifficulty.QUICK_FIRE),
        q("fr_q3", "friendship", "Friendship & Personality", "One friend you know you could call at 3 AM without explaining why?", QuestionDifficulty.QUICK_FIRE),
        q("fr_q4", "friendship", "Friendship & Personality", "Small circle of 3 deep friends or a massive social crew?", QuestionDifficulty.QUICK_FIRE),
        q("fr_q5", "friendship", "Friendship & Personality", "What is one personality trait of yours that people misunderstand at first?", QuestionDifficulty.QUICK_FIRE),
        q("fr_d1", "friendship", "Friendship & Personality", "Why do some effortless childhood friendships fade, while others survive years of silence?", QuestionDifficulty.DEEP_DIVE),
        q("fr_d2", "friendship", "Friendship & Personality", "How do you tell the difference between outgrowing someone and simply not making enough effort?", QuestionDifficulty.DEEP_DIVE),
        q("fr_d3", "friendship", "Friendship & Personality", "What part of your personality took you the longest to accept and appreciate?", QuestionDifficulty.DEEP_DIVE),

        // 13. Indian Culture
        q("ic_q1", "indian_culture", "Indian Culture", "What is your absolute favourite Indian street food?", QuestionDifficulty.QUICK_FIRE),
        q("ic_q2", "indian_culture", "Indian Culture", "Which Indian festival brings out the happiest version of you?", QuestionDifficulty.QUICK_FIRE),
        q("ic_q3", "indian_culture", "Indian Culture", "One Indian city or town whose vibe you fell in love with?", QuestionDifficulty.QUICK_FIRE),
        q("ic_q4", "indian_culture", "Indian Culture", "Chai or filter coffee — and how specific are you about how it's made?", QuestionDifficulty.QUICK_FIRE),
        q("ic_q5", "indian_culture", "Indian Culture", "One traditional family ritual or value you definitely want to carry forward?", QuestionDifficulty.QUICK_FIRE),
        q("ic_d1", "indian_culture", "Indian Culture", "How do you balance honoring family expectations and traditions while building an independent life?", QuestionDifficulty.DEEP_DIVE),
        q("ic_d2", "indian_culture", "Indian Culture", "What aspect of Indian culture deserves far more global appreciation than it currently gets?", QuestionDifficulty.DEEP_DIVE),
        q("ic_d3", "indian_culture", "Indian Culture", "Are regional languages and local storytelling thriving or slowly fading among younger generations?", QuestionDifficulty.DEEP_DIVE),

        // 14. Thought-Provoking & Spicy Takes
        q("ct_q1", "controversial", "Thought-Provoking Takes", "What is one completely harmless opinion you hold that always sparks debate?", QuestionDifficulty.QUICK_FIRE),
        q("ct_q2", "controversial", "Thought-Provoking Takes", "Is hustle culture inspiring or mostly exhausting?", QuestionDifficulty.QUICK_FIRE),
        q("ct_q3", "controversial", "Thought-Provoking Takes", "Does money actually buy happiness past a certain point?", QuestionDifficulty.QUICK_FIRE),
        q("ct_q4", "controversial", "Thought-Provoking Takes", "Are college degrees still worth the hype, or overrated today?", QuestionDifficulty.QUICK_FIRE),
        q("ct_q5", "controversial", "Thought-Provoking Takes", "Would you forgive betrayal if the apology was truly genuine?", QuestionDifficulty.QUICK_FIRE),
        q("ct_d1", "controversial", "Thought-Provoking Takes", "Is cancel culture a tool for accountability, or has it turned into impatient public outrage?", QuestionDifficulty.DEEP_DIVE),
        q("ct_d2", "controversial", "Thought-Provoking Takes", "If you knew nobody would ever judge you, what would you do differently starting tomorrow?", QuestionDifficulty.DEEP_DIVE),
        q("ct_d3", "controversial", "Thought-Provoking Takes", "Should art always be separated from the personal flaws of the artist who created it?", QuestionDifficulty.DEEP_DIVE),
        q("ct_d4", "controversial", "Thought-Provoking Takes", "Is it better to be brutally honest with people you care about or gently diplomatic?", QuestionDifficulty.DEEP_DIVE)
    )

    fun getQuestionsForCategory(
        categoryId: String,
        difficulty: QuestionDifficulty? = null
    ): List<QuestionItem> {
        return allQuestions.filter { q ->
            q.categoryId == categoryId &&
                (difficulty == null || difficulty == QuestionDifficulty.MIXED || q.difficulty == difficulty)
        }
    }
}
