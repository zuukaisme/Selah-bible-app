package com.example.data.content

import androidx.annotation.DrawableRes
import com.example.R

data class SermonScriptureLink(
  val label: String,
  val bookId: String,
  val chapter: Int,
)

data class SermonItem(
  val id: String,
  val title: String,
  val series: String,
  val speaker: String,
  val readMinutes: Int,
  val summary: String,
  @DrawableRes val imageRes: Int,
  val scriptureLinks: List<SermonScriptureLink>,
  val paragraphs: List<String>,
  val takeaways: List<String>,
  val reflectionQuestion: String,
)

data class GuidedPrayerTemplate(
  val id: String,
  val title: String,
  val theme: String,
  val verseRef: String,
  val prayerText: String,
)

object SermonCatalog {
  val seriesFilters = listOf("All", "Grace & Faith", "Prayer & Peace", "Wisdom")

  val sermons: List<SermonItem> = listOf(
    SermonItem(
      id = "sermon_still_waters",
      title = "The Courage of Stillness",
      series = "Prayer & Peace",
      speaker = "Pastor Samuel Brooks",
      readMinutes = 6,
      summary = "Why Psalm 46 invites us to lay down frantic striving and anchor our souls in God's unshakeable refuge.",
      imageRes = R.drawable.img_sermon_peace,
      scriptureLinks = listOf(
        SermonScriptureLink("Psalm 46", "psalms", 46),
        SermonScriptureLink("Psalm 23", "psalms", 23),
      ),
      paragraphs = listOf(
        "Notice the setting of Psalm 46: mountains are trembling, waters roar, and nations are in uproar. The psalmist does not tell us to be still because life is quiet; he tells us to be still in the middle of the storm because God is present within the city.",
        "In Hebrew, the word 'Selah' invites the reader to pause, lift their eyes, and let the weight of truth settle into the heart. Stillness is not passive resignation—it is active confidence in who holds tomorrow.",
        "When we slow down long enough to listen, anxiety loses its monopoly on our attention. The Shepherd does not merely point toward green pastures from a distance; He walks with us through every valley.",
      ),
      takeaways = listOf(
        "Peace is rooted in God's presence, not the absence of trouble.",
        "Create a two-minute 'Selah pause' before opening messages each morning.",
        "Replace hurried worry with a spoken statement of trust from Psalm 46:1.",
      ),
      reflectionQuestion = "Where in your week are you trying to carry in your own strength what God invites you to surrender?",
    ),
    SermonItem(
      id = "sermon_prodigal_welcome",
      title = "Running Toward Grace",
      series = "Grace & Faith",
      speaker = "Dr. Miriam Okafor",
      readMinutes = 7,
      summary = "Exploring the Father's open-armed welcome in Luke 15 and what unconditional grace frees us to become.",
      imageRes = R.drawable.img_sermon_grace,
      scriptureLinks = listOf(
        SermonScriptureLink("Luke 15", "luke", 15),
        SermonScriptureLink("Romans 8", "romans", 8),
      ),
      paragraphs = listOf(
        "In the ancient Near East, dignified elders did not run. Yet in Jesus' parable, while the younger son was still a long way off, the father saw him, felt deep compassion, and ran to embrace him before a single rehearsed apology could be finished.",
        "Both sons misunderstood the father's heart—one ran away in rebellion, while the older brother stayed home believing love had to be earned by performance. Both needed grace.",
        "Romans 8 echoes that same welcome: nothing in height or depth can separate us from God's love. When we know we are already loved, obedience shifts from fearful duty to joyful gratitude.",
      ),
      takeaways = listOf(
        "Grace meets you while you are still on the road home.",
        "Avoid measuring your worth—or someone else's—strictly by outward performance.",
        "Celebrate restoration wherever you see even small steps of renewal.",
      ),
      reflectionQuestion = "Do you relate more today to the weary traveler or the duty-bound older sibling, and what does the Father speak over you?",
    ),
    SermonItem(
      id = "sermon_abiding_vine",
      title = "Rooted in the True Vine",
      series = "Grace & Faith",
      speaker = "Pastor Elena Vance",
      readMinutes = 5,
      summary = "Jesus' invitation in John 15 to trade spiritual exhaustion for quiet, connected fruitfulness.",
      imageRes = R.drawable.img_verse_of_day_banner,
      scriptureLinks = listOf(
        SermonScriptureLink("John 15", "john", 15),
        SermonScriptureLink("Psalm 1", "psalms", 1),
      ),
      paragraphs = listOf(
        "A branch never strains to manufacture fruit by sheer willpower; its sole calling is to stay attached to the life-giving sap of the vine. When Jesus says 'Abide in Me,' He offers rhythm rather than burnout.",
        "Psalm 1 pictures that same grounded life: a tree planted beside steady streams of water, whose leaves stay green even in dry seasons because its roots reach beneath the surface.",
        "Joy becomes full when our daily habits—reading, praying, forgiving—flow out of friendship with Christ rather than a checklist.",
      ),
      takeaways = listOf(
        "Connection always precedes lasting fruitfulness.",
        "Guard quiet rhythms that keep your roots near living water.",
        "Look for small ways to pass Jesus' love onward today.",
      ),
      reflectionQuestion = "What daily habit helps you feel genuinely connected to God rather than rushed?",
    ),
    SermonItem(
      id = "sermon_anxious_to_peace",
      title = "Guarded Hearts in Heavy Times",
      series = "Prayer & Peace",
      speaker = "Rev. Caleb Mensah",
      readMinutes = 6,
      summary = "How Philippians 4 turns anxious thoughts into honest prayer wrapped in thanksgiving.",
      imageRes = R.drawable.img_prayer_garden,
      scriptureLinks = listOf(
        SermonScriptureLink("Philippians 4", "philippians", 4),
        SermonScriptureLink("Matthew 6", "matthew", 6),
      ),
      paragraphs = listOf(
        "Paul writes 'Rejoice in the Lord always' not from a sunlit resort, but from a Roman prison cell. His joy was rooted in a Person whose faithfulness outlasted his circumstances.",
        "Notice the sequence in Philippians 4:6-7: honest prayer, humble petition, and intentional thanksgiving. When we bring every detail to God with thanks for past faithfulness, a sentinel peace stands guard at the door of our hearts.",
        "Then Paul gives our minds a healthy diet: whatever is true, honorable, pure, and lovely—dwell there. What fills our meditation shapes the climate of our soul.",
      ),
      takeaways = listOf(
        "Turn each recurring worry into a specific, honest prayer.",
        "Pair every petition with one concrete reason for gratitude.",
        "Curate what you dwell on before sleep and upon waking.",
      ),
      reflectionQuestion = "What one worry can you intentionally hand over in prayer right now with thanks?",
    ),
    SermonItem(
      id = "sermon_straight_paths",
      title = "Walking by Steady Wisdom",
      series = "Wisdom",
      speaker = "Dr. Hannah Lin",
      readMinutes = 5,
      summary = "Learning from Proverbs 3 and James 1 how God supplies generous wisdom when the road ahead feels unclear.",
      imageRes = R.drawable.img_sermon_grace,
      scriptureLinks = listOf(
        SermonScriptureLink("Proverbs 3", "proverbs", 3),
        SermonScriptureLink("James 1", "james", 1),
      ),
      paragraphs = listOf(
        "Most of us want a glowing map for the next five years, yet Scripture consistently offers a lantern for the next step. Trusting with all our heart means refusing to treat God as a backup plan.",
        "James reminds us that God gives wisdom generously and without scolding anyone who asks. Even seasons of testing become classrooms of endurance when we stay swift to hear and slow to speak.",
        "Wisdom in Scripture is never mere cleverness; it is skillful, loving obedience practiced in ordinary Tuesdays.",
      ),
      takeaways = listOf(
        "Ask freely for wisdom whenever you feel stretched thin.",
        "Practice being swift to listen and slow to speak in tense conversations.",
        "Acknowledge God in small daily choices, not only major crossroads.",
      ),
      reflectionQuestion = "What decision in front of you needs patient listening before action?",
    ),
    SermonItem(
      id = "sermon_all_things_new",
      title = "The Hope of Everything Made New",
      series = "Wisdom",
      speaker = "Pastor Samuel Brooks",
      readMinutes = 6,
      summary = "Fixing our horizon on Revelation 21 and Isaiah 40—why Christian hope gives courage for today.",
      imageRes = R.drawable.img_sermon_peace,
      scriptureLinks = listOf(
        SermonScriptureLink("Revelation 21", "revelation", 21),
        SermonScriptureLink("Isaiah 40", "isaiah", 40),
      ),
      paragraphs = listOf(
        "Christian hope is not wishful optimism that ignores grief; it is the certainty that the One who wipes every tear will make all things new.",
        "Because the end of the story is secured in love, no act of mercy, quiet prayer, or faithful endurance today is ever forgotten or wasted.",
        "Isaiah promises that those who wait on the Lord exchange weariness for wings like eagles—soaring above despair, running the marathon, and walking faithfully step by step.",
      ),
      takeaways = listOf(
        "Grief is real, and God promises personal tenderness for every tear.",
        "Hope empowers present faithfulness and courage.",
        "Wait on the Lord when your own strength runs low.",
      ),
      reflectionQuestion = "How does remembering God's promised future bring strength to a heavy part of your present?",
    ),
  )

  val guidedPrayers: List<GuidedPrayerTemplate> = listOf(
    GuidedPrayerTemplate(
      id = "gp_morning",
      title = "Morning Surrender",
      theme = "Peace",
      verseRef = "Psalm 23:1-3",
      prayerText = "Shepherd of my soul, thank You for the gift of this new morning. Quiet my anxious thoughts, guide my steps into what truly matters, and let Your kindness overflow through my words today.",
    ),
    GuidedPrayerTemplate(
      id = "gp_wisdom",
      title = "Prayer for Clarity",
      theme = "Guidance",
      verseRef = "James 1:5",
      prayerText = "Father of lights, You give wisdom generously without reproach. Shine light on the choices before me, guard me from pride or haste, and give me courage to follow where You lead.",
    ),
    GuidedPrayerTemplate(
      id = "gp_strength",
      title = "When I Feel Weary",
      theme = "Strength",
      verseRef = "Isaiah 40:29-31",
      prayerText = "Lord, You never grow tired or weary. I bring You my depleted energy and heavy responsibilities. Renew my strength as I wait quietly before You.",
    ),
    GuidedPrayerTemplate(
      id = "gp_gratitude",
      title = "Evening Thanksgiving",
      theme = "Gratitude",
      verseRef = "Psalm 103:1-4",
      prayerText = "Bless the Lord, O my soul. Thank You for every unseen mercy, every conversation, and every grace that sustained me today. I rest safely in Your care tonight.",
    ),
  )
}
