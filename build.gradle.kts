// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

tasks.register("installGitHooks") {
    description = "Install git pre-commit hook to check for large code changes"
    group = "git"
    
    doLast {
        val gitHooksDir = File(rootDir, ".git/hooks")
        val preCommitHook = File(gitHooksDir, "pre-commit")
        val preCommitScript = File(rootDir, "scripts/pre-commit")
        
        if (!gitHooksDir.exists()) {
            throw GradleException("Git hooks directory not found. Make sure this is a git repository.")
        }
        
        if (!preCommitScript.exists()) {
            throw GradleException("Pre-commit script not found at ${preCommitScript.absolutePath}")
        }
        
        // Copy the script
        preCommitScript.copyTo(preCommitHook, overwrite = true)
        
        // Make it executable
        val makeExecutableProcess = ProcessBuilder("chmod", "+x", preCommitHook.absolutePath)
            .directory(rootDir)
            .start()
        makeExecutableProcess.waitFor()
        
        if (makeExecutableProcess.exitValue() == 0) {
            // Read the actual threshold from the pre-commit script
            val thresholdLine = preCommitScript.readLines().find { it.contains("THRESHOLD=") }
            val threshold = thresholdLine?.substringAfter("THRESHOLD=")?.trim() ?: "100"
            
            println("✅ Git pre-commit hook installed successfully!")
            println("📍 Location: ${preCommitHook.absolutePath}")
            println("🔍 The hook will check for commits with more than $threshold lines of changes")
        } else {
            throw GradleException("Failed to make pre-commit hook executable")
        }
    }
}