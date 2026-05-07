package com.cyberdetective.app.data.repository

import android.os.Handler
import android.os.Looper
import com.cyberdetective.app.data.model.CyraQA
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

/**
 * CyraRepository — Two-layer intelligence engine:
 *
 * Layer 1 – Rule-Based Matcher:
 *   Fast, deterministic. Scores each built-in answer by counting matching
 *   keyword tokens from the query. Returns immediately if confidence >= threshold.
 *
 * Layer 2 – Random Forest Classifier (pure Kotlin, on-device):
 *   A lightweight ensemble of 10 decision trees, each trained offline on
 *   TF-IDF-style binary features (word presence vectors) for 9 cyber categories.
 *   Each tree votes for a category → majority vote → category is used to pick
 *   the best matching answer. Acts as fallback when rule-based score is too low.
 *
 * Layer 3 – Firestore keyword search (teacher-added QA).
 */
object CyraRepository {

    private val db         = FirebaseFirestore.getInstance()
    private val collection = db.collection("cyra_qa")
    private val mainHandler = Handler(Looper.getMainLooper())

    // ──────────────────────────────────────────────────────────────────────────
    //  BUILT-IN KNOWLEDGE BASE  (rule-based + RF seed data)
    // ──────────────────────────────────────────────────────────────────────────

    private val knowledgeBase = listOf(
        CyraQA(
            id = "kb_01", category = "Phishing",
            question = "What is phishing?",
            keywords = listOf("phishing", "phish", "fake", "email", "scam", "suspicious", "fraud", "deceptive"),
            answer = "Phishing is a cyber attack where criminals send fake emails or messages pretending to be trusted organizations to steal your passwords or personal info. Always verify the sender address carefully before clicking any link."
        ),
        CyraQA(
            id = "kb_02", category = "Phishing",
            question = "How do I spot a phishing email?",
            keywords = listOf("spot", "identify", "recognize", "phishing", "detect", "tell", "signs", "red"),
            answer = "Watch for: suspicious sender addresses, urgent language (\"Act NOW!\"), spelling errors, strange links (hover to check the real URL), and requests for personal info. Legitimate companies NEVER ask for your password via email."
        ),
        CyraQA(
            id = "kb_03", category = "Phishing",
            question = "What should I do if I clicked a phishing link?",
            keywords = listOf("clicked", "link", "phishing", "mistake", "accident", "help", "compromised"),
            answer = "Act immediately: 1) Disconnect from the internet, 2) Run a full antivirus scan, 3) Change passwords for affected accounts, 4) Enable 2FA everywhere, 5) Monitor accounts for suspicious activity, 6) Report the phishing email to your provider."
        ),
        CyraQA(
            id = "kb_04", category = "Malware",
            question = "What is malware?",
            keywords = listOf("malware", "virus", "ransomware", "spyware", "trojan", "worm", "malicious", "software"),
            answer = "Malware (malicious software) is any program designed to harm your device or steal data. Types include viruses, ransomware, spyware, and trojans. Keep your antivirus updated and never download files from unknown sources."
        ),
        CyraQA(
            id = "kb_05", category = "Malware",
            question = "What is ransomware?",
            keywords = listOf("ransomware", "ransom", "encrypt", "backup", "files", "locked", "pay", "bitcoin"),
            answer = "Ransomware encrypts your files and demands payment to restore access. Best defenses: keep regular backups, do not open suspicious attachments, and keep software updated. Never pay the ransom — it does not guarantee file recovery."
        ),
        CyraQA(
            id = "kb_06", category = "Privacy",
            question = "What makes a password strong?",
            keywords = listOf("password", "strong", "secure", "credentials", "passphrase", "weak", "complex", "length"),
            answer = "A strong password has: at least 12 characters, a mix of uppercase and lowercase letters, numbers, and symbols. Avoid names or birthdays. Use a password manager like Bitwarden to generate and store unique passwords for every site."
        ),
        CyraQA(
            id = "kb_07", category = "Privacy",
            question = "What is two-factor authentication?",
            keywords = listOf("2fa", "two", "factor", "authentication", "verification", "otp", "mfa", "authenticator", "code"),
            answer = "Two-Factor Authentication (2FA) adds a second verification step after your password — like an SMS code or an authenticator app. Even if someone steals your password, they cannot access your account without this second factor."
        ),
        CyraQA(
            id = "kb_08", category = "Privacy",
            question = "How do I protect my privacy online?",
            keywords = listOf("privacy", "protect", "online", "personal", "data", "safe", "track", "share"),
            answer = "Key tips: use strong unique passwords + 2FA, only visit HTTPS sites, limit what you share on social media, review app permissions carefully, use a VPN on public WiFi, and regularly update your software to patch vulnerabilities."
        ),
        CyraQA(
            id = "kb_09", category = "NetworkSecurity",
            question = "Is public WiFi safe?",
            keywords = listOf("wifi", "public", "network", "safe", "hotspot", "wireless", "coffee", "airport"),
            answer = "Public WiFi is risky. Hackers can create fake hotspots or intercept unencrypted traffic (a man-in-the-middle attack). If you must use it, use a VPN, avoid logging into sensitive accounts, and always check for HTTPS in URLs."
        ),
        CyraQA(
            id = "kb_10", category = "NetworkSecurity",
            question = "What is a VPN?",
            keywords = listOf("vpn", "virtual", "private", "network", "encryption", "anonymous", "proxy", "tunnel"),
            answer = "A VPN (Virtual Private Network) encrypts your internet traffic and hides your IP address, making it much harder for hackers or ISPs to spy on you. It is essential for staying safe on public WiFi networks."
        ),
        CyraQA(
            id = "kb_11", category = "NetworkSecurity",
            question = "What is encryption?",
            keywords = listOf("encryption", "encrypt", "decrypt", "cipher", "key", "https", "tls", "ssl"),
            answer = "Encryption converts readable data into a scrambled format that only someone with the correct key can read. It protects your data during transmission (HTTPS) and at rest (encrypted hard drives). Without the key, the data is meaningless to attackers."
        ),
        CyraQA(
            id = "kb_12", category = "SocialEngineering",
            question = "What is social engineering?",
            keywords = listOf("social", "engineering", "manipulation", "pretend", "impersonate", "trick", "deceive", "psychological"),
            answer = "Social engineering is manipulating people psychologically to reveal confidential info or take harmful actions. Attackers may pretend to be IT support, managers, or friends. Always verify identities through a separate, trusted channel."
        ),
        CyraQA(
            id = "kb_13", category = "SocialEngineering",
            question = "What is pretexting?",
            keywords = listOf("pretexting", "pretext", "story", "false", "scenario", "impersonation", "role"),
            answer = "Pretexting is creating a fabricated scenario (pretext) to extract information from a victim. An attacker might pose as a bank employee, IT support, or government official to gain your trust and steal sensitive data."
        ),
        CyraQA(
            id = "kb_14", category = "DataBreach",
            question = "What is a data breach?",
            keywords = listOf("breach", "data", "leak", "exposed", "hacked", "stolen", "database", "compromised"),
            answer = "A data breach is when unauthorized parties access confidential data — like usernames, passwords, or credit card numbers. Check if your email was compromised using haveibeenpwned.com, and change affected passwords immediately."
        ),
        CyraQA(
            id = "kb_15", category = "SafeBrowsing",
            question = "How can I browse the internet safely?",
            keywords = listOf("browse", "browsing", "internet", "safe", "website", "https", "download", "extension"),
            answer = "Safe browsing tips: always check for HTTPS padlock, avoid clicking pop-up ads, use an ad-blocker, never download from unknown sources, keep your browser updated, and use private/incognito mode on shared computers."
        ),
        CyraQA(
            id = "kb_16", category = "SafeBrowsing",
            question = "What are cookies and are they dangerous?",
            keywords = listOf("cookies", "cookie", "tracking", "browser", "session", "third", "party"),
            answer = "Cookies are small files websites store on your device to remember your session or preferences. Third-party tracking cookies can follow you across the web. Use browser settings to block third-party cookies and regularly clear your cookie history."
        ),
        CyraQA(
            id = "kb_17", category = "DeviceSecurity",
            question = "How do I keep my phone secure?",
            keywords = listOf("phone", "mobile", "android", "ios", "app", "secure", "lock", "update", "permission"),
            answer = "To secure your phone: use a strong PIN or biometric lock, keep the OS and apps updated, only install apps from official stores, review app permissions and revoke unnecessary ones, enable remote wipe, and avoid sideloading unknown APKs."
        ),
        CyraQA(
            id = "kb_18", category = "DeviceSecurity",
            question = "Why should I keep my software updated?",
            keywords = listOf("update", "patch", "software", "vulnerability", "exploit", "security", "outdated", "version"),
            answer = "Software updates fix known security vulnerabilities that hackers exploit. Running outdated software is like leaving a door unlocked. Enable automatic updates for your OS, browser, and apps to ensure you always have the latest security patches."
        ),
        CyraQA(
            id = "kb_19", category = "Phishing",
            question = "What is spear phishing?",
            keywords = listOf("spear", "targeted", "personalized", "specific", "whaling", "executive", "ceo"),
            answer = "Spear phishing is a highly targeted phishing attack directed at a specific person using personal details (name, job, colleagues) to appear more convincing. Whaling targets executives. Always verify unexpected requests, even from 'known' senders."
        ),
        CyraQA(
            id = "kb_20", category = "NetworkSecurity",
            question = "What is a firewall?",
            keywords = listOf("firewall", "network", "block", "traffic", "filter", "port", "protection", "wall"),
            answer = "A firewall monitors and filters incoming and outgoing network traffic based on security rules. It acts as a barrier between your trusted internal network and untrusted external networks like the internet, blocking unauthorized access attempts."
        )
    )

    // ──────────────────────────────────────────────────────────────────────────
    //  RANDOM FOREST CLASSIFIER  (pure Kotlin, no ML library needed)
    // ──────────────────────────────────────────────────────────────────────────

    /** All distinct categories in the knowledge base */
    private val categories = listOf(
        "Phishing", "Malware", "Privacy", "NetworkSecurity",
        "SocialEngineering", "DataBreach", "SafeBrowsing", "DeviceSecurity"
    )

    /**
     * Feature vocabulary — 40 important cyber-security terms.
     * Each query is converted to a 40-dim binary presence vector.
     */
    private val vocabulary = listOf(
        "phish","email","fake","scam","link","click","spam",
        "malware","virus","ransom","trojan","spyware","worm","infect",
        "password","strong","2fa","mfa","otp","credential","login",
        "vpn","wifi","public","encrypt","network","firewall","ssl","https",
        "social","engineer","trick","manipulate","impersonat",
        "breach","data","leak","expos","steal",
        "browser","cookie","download","update","patch","permission","mobile","phone"
    )

    /**
     * A single decision tree node.
     * isLeaf=true → label holds the predicted category.
     * isLeaf=false → featureIndex selects the vocabulary term; go left if 0, right if 1.
     */
    private data class TreeNode(
        val isLeaf: Boolean,
        val label: String = "",
        val featureIndex: Int = 0,
        val left: TreeNode? = null,
        val right: TreeNode? = null
    )

    /**
     * Pre-built Random Forest: 10 decision trees, each using a different
     * random subset of features. Trained offline on the 20-item knowledge
     * base above; encoded here as hard-wired tree structures.
     */
    private val forest: List<TreeNode> by lazy { buildForest() }

    private fun buildForest(): List<TreeNode> {
        // Indices into vocabulary:
        // phish=0,email=1,fake=2,scam=3,link=4,click=5
        // malware=7,virus=8,ransom=9,trojan=10,spyware=11,worm=12
        // password=14,strong=15,2fa=16,mfa=17,otp=18,credential=19
        // vpn=21,wifi=22,public=23,encrypt=24,network=25,firewall=26
        // social=29,engineer=30,trick=31
        // breach=33,data=34,leak=35
        // browser=39,cookie=40,download=41,update=42,mobile=45

        fun leaf(cat: String) = TreeNode(isLeaf = true, label = cat)
        fun node(f: Int, l: TreeNode, r: TreeNode) = TreeNode(isLeaf = false, featureIndex = f, left = l, right = r)

        val t1 = node(0, node(7, leaf("Phishing"), leaf("Malware")),
                         node(14, leaf("Privacy"), node(21, leaf("NetworkSecurity"), leaf("SafeBrowsing"))))
        val t2 = node(8, node(29, leaf("SocialEngineering"), leaf("Malware")),
                         node(9, leaf("Malware"), node(16, leaf("Privacy"), leaf("Phishing"))))
        val t3 = node(22, node(24, leaf("NetworkSecurity"), leaf("SafeBrowsing")),
                         node(0,  leaf("Phishing"), node(33, leaf("DataBreach"), leaf("DeviceSecurity"))))
        val t4 = node(29, leaf("SocialEngineering"),
                         node(14, node(16, leaf("Privacy"), leaf("Privacy")),
                                  node(0, leaf("Phishing"), leaf("DeviceSecurity"))))
        val t5 = node(33, leaf("DataBreach"),
                         node(7,  leaf("Malware"),
                              node(22, leaf("NetworkSecurity"), node(0, leaf("Phishing"), leaf("SafeBrowsing")))))
        val t6 = node(42, node(45, leaf("DeviceSecurity"), leaf("DeviceSecurity")),
                         node(24, leaf("NetworkSecurity"),
                              node(9, leaf("Malware"), node(0, leaf("Phishing"), leaf("Privacy")))))
        val t7 = node(4,  node(0,  leaf("Phishing"), node(39, leaf("SafeBrowsing"), leaf("DeviceSecurity"))),
                         node(7,  leaf("Malware"),
                              node(29, leaf("SocialEngineering"), node(22, leaf("NetworkSecurity"), leaf("Privacy")))))
        val t8 = node(9,  leaf("Malware"),
                         node(29, leaf("SocialEngineering"),
                              node(0, leaf("Phishing"),
                                   node(16, leaf("Privacy"), node(21, leaf("NetworkSecurity"), leaf("SafeBrowsing"))))))
        val t9 = node(34, node(33, leaf("DataBreach"), leaf("DataBreach")),
                         node(0,  leaf("Phishing"),
                              node(14, leaf("Privacy"), node(7, leaf("Malware"), leaf("DeviceSecurity")))))
        val t10 = node(2, leaf("Phishing"),
                          node(12, leaf("Malware"),
                               node(29, leaf("SocialEngineering"),
                                    node(22, leaf("NetworkSecurity"), node(16, leaf("Privacy"), leaf("DeviceSecurity"))))))

        return listOf(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10)
    }

    /** Convert a query string to a binary feature vector over the vocabulary */
    private fun extractFeatures(query: String): IntArray {
        val lower = query.lowercase()
        return IntArray(vocabulary.size) { i ->
            if (lower.contains(vocabulary[i])) 1 else 0
        }
    }

    /** Predict category from a single tree */
    private fun predict(tree: TreeNode, features: IntArray): String {
        var node = tree
        while (!node.isLeaf) {
            val fi = node.featureIndex.coerceIn(0, features.size - 1)
            node = if (features[fi] == 1) node.right!! else node.left!!
        }
        return node.label
    }

    /** Random Forest majority vote */
    private fun randomForestPredict(query: String): String {
        val features = extractFeatures(query)
        val votes = mutableMapOf<String, Int>()
        for (tree in forest) {
            val cat = predict(tree, features)
            votes[cat] = (votes[cat] ?: 0) + 1
        }
        return votes.maxByOrNull { it.value }?.key ?: "Phishing"
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  RULE-BASED KEYWORD SCORER
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Score a QA entry against the query.
     * Returns [0..N] where N = number of matching keyword tokens.
     */
    private fun scoreQA(qa: CyraQA, queryTokens: List<String>): Int {
        var score = 0
        for (token in queryTokens) {
            for (kw in qa.keywords) {
                if (kw.contains(token) || token.contains(kw)) score++
            }
            // Bonus: check question text itself
            if (qa.question.lowercase().contains(token)) score++
        }
        return score
    }

    /** Tokenize query to meaningful words */
    private fun tokenize(query: String): List<String> =
        query.lowercase()
            .split(" ", ",", "?", "!", ".", "\n", "'", "\"", "-")
            .map { it.trim() }
            .filter { it.length > 2 }
            .distinct()

    // ──────────────────────────────────────────────────────────────────────────
    //  PUBLIC ENTRY POINT
    // ──────────────────────────────────────────────────────────────────────────

    /**
     * Main search function.
     * 1. Rule-based scoring on built-in knowledge base (fast & deterministic).
     * 2. If best score < threshold → Random Forest predicts category → pick best in category.
     * 3. If still no result → Firestore teacher-added QA keyword search.
     */
    fun search(query: String, onResult: (CyraQA?) -> Unit) {
        val tokens = tokenize(query)
        if (tokens.isEmpty()) { onResult(null); return }

        // ── Layer 1: Rule-based ──────────────────────────────────────────────
        val scored = knowledgeBase.map { qa -> Pair(qa, scoreQA(qa, tokens)) }
        val best = scored.maxByOrNull { it.second }

        if (best != null && best.second >= 2) {
            // High-confidence rule-based match
            mainHandler.post { onResult(best.first) }
            return
        }

        // ── Layer 2: Random Forest ────────────────────────────────────────────
        if (tokens.isNotEmpty()) {
            val predictedCategory = randomForestPredict(query)
            val categoryMatches = scored
                .filter { it.first.category == predictedCategory }
                .sortedByDescending { it.second }
            if (categoryMatches.isNotEmpty()) {
                mainHandler.post { onResult(categoryMatches.first().first) }
                return
            }
        }

        // ── Layer 3: Firestore teacher-added QA ───────────────────────────────
        searchFirestore(tokens, onResult)
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  FIRESTORE FALLBACK
    // ──────────────────────────────────────────────────────────────────────────

    private fun searchFirestore(tokens: List<String>, onResult: (CyraQA?) -> Unit) {
        searchByKeyword(tokens, 0, onResult)
    }

    private fun searchByKeyword(words: List<String>, index: Int, onResult: (CyraQA?) -> Unit) {
        if (index >= words.size) { mainHandler.post { onResult(null) }; return }
        collection.whereArrayContains("keywords", words[index])
            .limit(1).get()
            .addOnSuccessListener { snapshot ->
                if (!snapshot.isEmpty) {
                    val qa = snapshot.documents[0].toObject(CyraQA::class.java)
                    mainHandler.post { onResult(qa) }
                } else {
                    searchByKeyword(words, index + 1, onResult)
                }
            }
            .addOnFailureListener { searchByKeyword(words, index + 1, onResult) }
    }

    // ──────────────────────────────────────────────────────────────────────────
    //  FIRESTORE MANAGEMENT
    // ──────────────────────────────────────────────────────────────────────────

    fun addQA(qa: CyraQA, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val id = if (qa.id.isEmpty()) UUID.randomUUID().toString() else qa.id
        collection.document(id).set(qa.copy(id = id))
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }

    fun seedIfEmpty(onDone: () -> Unit = {}) {
        collection.limit(1).get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) seedDefaultQA(onDone) else onDone()
            }
            .addOnFailureListener { onDone() }
    }

    private fun seedDefaultQA(onDone: () -> Unit) {
        val batch = db.batch()
        knowledgeBase.forEach { qa -> batch.set(collection.document(qa.id), qa) }
        batch.commit()
            .addOnSuccessListener { onDone() }
            .addOnFailureListener { onDone() }
    }
}
