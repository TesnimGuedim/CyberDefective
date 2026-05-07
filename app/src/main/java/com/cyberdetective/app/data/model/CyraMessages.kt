package com.cyberdetective.app.data.model

object CyraMessages {

    // ── Welcome messages (no emojis) ──────────────────────────────────────────
    val welcomeMessages = listOf(
        "Hey Detective! I'm Cyra, your AI cybersecurity partner. Ask me anything to stay safe online!",
        "Welcome back, Detective! Ready to sharpen your cybersecurity skills? I've got knowledge ready for you.",
        "Hello, partner! The digital world needs your protection. Let's investigate together."
    )

    // ── Hint messages per category ──────────────────────────────────────────
    val hints = mapOf(
        "Phishing" to listOf(
            "Hint: Always check the sender's email address carefully. Scammers use addresses that look real but have tiny differences.",
            "Hint: Look for spelling mistakes and grammar errors — professional organizations always proofread their emails.",
            "Hint: Be suspicious of emails creating false urgency. Legitimate companies give you time to respond.",
            "Hint: Hover over links before clicking — the real URL might be completely different from what is displayed."
        ),
        "SocialEngineering" to listOf(
            "Hint: Social engineers often pretend to be authority figures (IT support, bank staff) to gain your trust.",
            "Hint: If someone online asks you to keep a request secret, that is a major red flag.",
            "Hint: Always verify identities through a different channel — call them separately or ask in person.",
            "Hint: Stop and ask WHY someone would actually need your personal information right now."
        ),
        "Social Engineering" to listOf(
            "Hint: Social engineers often pretend to be authority figures to gain your trust.",
            "Hint: If someone asks you to keep a secret, especially online, that is a big red flag.",
            "Hint: Always verify identities through a different channel.",
            "Hint: Think about WHY someone would need your personal information."
        ),
        "NetworkSecurity" to listOf(
            "Hint: Free and open WiFi networks can be traps set up by hackers to intercept your traffic.",
            "Hint: Always look for HTTPS and the padlock symbol in website URLs before entering any data.",
            "Hint: A VPN encrypts your data and helps protect you on public networks.",
            "Hint: If a WiFi network seems too convenient or free, verify it with staff before connecting."
        ),
        "Network Security" to listOf(
            "Hint: Free and open WiFi networks can be traps set by hackers.",
            "Hint: Always look for the padlock and HTTPS in website URLs.",
            "Hint: A VPN can help protect your data on public networks.",
            "Hint: If a WiFi network seems too good to be true, it probably is."
        ),
        "Malware" to listOf(
            "Hint: Never download attachments from unknown or unexpected senders — even if the name looks familiar.",
            "Hint: Keep your antivirus software updated — it is your device's digital immune system.",
            "Hint: Regular offline backups are your best defense against ransomware attacks.",
            "Hint: Executable files (.exe, .apk) from emails are almost always dangerous. Avoid them."
        ),
        "Privacy" to listOf(
            "Hint: Check what permissions an app requests. Does a calculator really need access to your contacts?",
            "Hint: Always download apps from official stores like Google Play or the App Store.",
            "Hint: Read privacy policies or at least the summary — your personal data is extremely valuable.",
            "Hint: If a service is completely free, your data is likely the product being sold."
        ),
        "DeviceSecurity" to listOf(
            "Hint: Lock your phone with a strong PIN or biometric. Physical access = full access to your data.",
            "Hint: Keep your OS and apps updated — updates patch known security vulnerabilities.",
            "Hint: Review app permissions regularly and revoke anything that seems excessive.",
            "Hint: Enable remote wipe on your device in case it is ever lost or stolen."
        ),
        "DataBreach" to listOf(
            "Hint: Use haveibeenpwned.com to check if your email has been exposed in a known data breach.",
            "Hint: After a breach, change your password immediately and enable 2FA on the affected account.",
            "Hint: Never reuse passwords across sites — a breach on one site should not affect others.",
            "Hint: Monitor your accounts for unusual activity after any suspected breach."
        ),
        "SafeBrowsing" to listOf(
            "Hint: Always verify HTTPS before entering any sensitive information on a website.",
            "Hint: Use a browser with a built-in ad blocker to avoid malvertising attacks.",
            "Hint: Never download files from pop-ups or unexpected browser prompts.",
            "Hint: Keep your browser and its extensions updated to avoid known exploits."
        )
    )

    // ── Success messages (no emojis) ──────────────────────────────────────────
    val successMessages = listOf(
        "Outstanding work, Detective! You cracked the case. Your cybersecurity instincts are getting sharper!",
        "Brilliant investigation! You are becoming a real cyber expert — the digital world is safer with you!",
        "Case solved! Your sharp analysis caught what others missed. Keep building those skills!",
        "Amazing job! You earned your reward. Every case solved is a real threat prevented!",
        "Incredible! You saw right through the cyber criminals' tactics. Nothing gets past you!"
    )

    // ── Failure messages (encouraging, no emojis) ─────────────────────────────
    val failureMessages = listOf(
        "Don't give up, Detective! Even the best investigators miss clues sometimes. Review what happened and come back stronger!",
        "Not quite right this time, but every mistake is a learning opportunity. Analyze the feedback and try again!",
        "That was a tough case! Let's review the explanation together so you are ready for the next challenge.",
        "Close, but not there yet. Go through the clues again carefully — I believe in you, Detective!"
    )

    // ── Encouragement (no emojis) ─────────────────────────────────────────────
    val encouragementMessages = listOf(
        "You are doing great! Keep analyzing those clues — the answer is in the details.",
        "Think carefully about each piece of evidence. A true detective considers everything.",
        "Remember what you learned in previous cases — the patterns repeat in the cyber world.",
        "You have got this, Detective! Trust your instincts and the knowledge you have built.",
        "Focus on the technical details — that is where the truth always hides."
    )

    // ── Learning tips (no emojis) ─────────────────────────────────────────────
    val learningTips = listOf(
        "Did you know? Over 90% of successful cyber attacks begin with a phishing email.",
        "Fact: The first computer virus was created in 1986 and was called 'Brain'.",
        "Tip: Using a password manager is one of the easiest ways to dramatically improve your security.",
        "Did you know? The average person has over 100 online accounts — each one a potential entry point.",
        "Tip: Enable 2FA wherever possible — it blocks 99.9% of automated account takeover attacks."
    )

    fun getRandomWelcome(): String      = welcomeMessages.random()
    fun getRandomHint(category: String): String =
        hints[category]?.random()
            ?: hints["Phishing"]!!.random()
    fun getRandomSuccess(): String      = successMessages.random()
    fun getRandomFailure(): String      = failureMessages.random()
    fun getRandomEncouragement(): String = encouragementMessages.random()
    fun getRandomTip(): String          = learningTips.random()
}
