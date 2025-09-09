# Android Pre-Commit Hook

A Git pre-commit hook for Android projects that prevents large commits and encourages smaller, focused changes for better code review and maintainability.

## 🎯 Purpose

This pre-commit hook helps maintain code quality by:
- **Preventing large commits** that are difficult to review
- **Encouraging smaller, focused commits** that represent single concerns
- **Providing clear feedback** about the size of changes being committed
- **Promoting better development practices** with incremental commits

## 📊 What It Checks

The hook analyzes your commit against the main branch and checks:
- **Committed changes** since branching from main
- **Staged changes** (what you're about to commit)
- **Total lines added/removed** compared to a configurable threshold (default: 100 lines)

> **Note**: The hook excludes unstaged changes from the analysis, focusing only on what's actually being committed.

## 🚀 Installation

### Using Gradle (Recommended)

```bash
./gradlew installGitHooks
```

This will:
- Copy the pre-commit script to `.git/hooks/pre-commit`
- Make it executable
- Display the current threshold setting

### Manual Installation

```bash
# Copy the script
cp scripts/pre-commit .git/hooks/pre-commit

# Make it executable
chmod +x .git/hooks/pre-commit
```

## 📋 Demo: How It Works

### Scenario 1: Small Commit (Allowed)

```bash
# Make a small change
echo "// Small comment" >> app/src/main/java/MainActivity.kt
git add .
git commit -m "Add small comment"
```

**Output:**
```
🔍 Checking commit size against main branch...
📊 Analyzing changes since branching from main...
📈 Change Statistics:
  Committed changes since main:
    Lines added: +0
    Lines removed: -0
    Net change: 0 lines

  Staged changes (about to commit):
    Lines added: +1
    Lines removed: -0
    Net change: 1 lines

  Total branch changes (no double counting):
    Lines added: +1
    Lines removed: -0
    Net change: 1 lines

✅ Change size looks good! (under 100 lines threshold)
```

### Scenario 2: Large Commit (Warning + Prompt)

```bash
# Make a large change (e.g., add 150 lines of code)
# ... add substantial code changes ...
git add .
git commit -m "Add large feature"
```

**Output:**
```
🔍 Checking commit size against main branch...
📊 Analyzing changes since branching from main...
📈 Change Statistics:
  Committed changes since main:
    Lines added: +50
    Lines removed: -10
    Net change: 40 lines

  Staged changes (about to commit):
    Lines added: +120
    Lines removed: -5
    Net change: 115 lines

  Total branch changes (no double counting):
    Lines added: +170
    Lines removed: -15
    Net change: 155 lines

⚠️  WARNING: Large code change detected!
Your branch has significant changes compared to main:
  - Added lines: 170 (threshold: 100)
  - Removed lines: 15 (threshold: 100)

💡 Consider breaking your changes into smaller commits:
  1. Split your changes into logical, focused commits
  2. Each commit should represent a single concern or feature
  3. Smaller commits are easier to review and debug
  4. Consider using 'git add -p' for selective staging

Do you want to continue with this large commit? (y/N):
```

### Scenario 3: Main Branch (Always Allowed)

```bash
git checkout main
git commit -m "Any change on main"
```

**Output:**
```
🔍 Checking commit size against main branch...
✅ You're on the main branch. Commit allowed.
```

## ⚙️ Configuration

### Changing the Threshold

Edit the `THRESHOLD` variable in `scripts/pre-commit`:

```bash
# Change from default 100 to 200 lines
THRESHOLD=200
```

The installation script will automatically detect and display the current threshold.

### Skipping the Hook

For emergency commits, you can bypass the hook:

```bash
git commit -m "Emergency fix" --no-verify
```

## 🔧 How It Works Technically

1. **Branch Detection**: Checks if you're on main/master branch (always allows)
2. **Merge Base**: Finds the common ancestor with the main branch
3. **Change Analysis**: Calculates three types of changes:
   - `git diff --numstat $merge_base HEAD` (committed changes)
   - `git diff --cached --numstat` (staged changes)
   - `git diff --numstat --cached $merge_base` (total: committed + staged)
4. **Threshold Check**: Compares total added/removed lines against threshold
5. **User Interaction**: Prompts for confirmation if threshold exceeded

## 📁 Project Structure

```
AndroidPreCommitHook/
├── scripts/
│   └── pre-commit              # The pre-commit hook script
├── build.gradle.kts            # Contains installGitHooks task
├── app/                        # Sample Android app
└── README.md                   # This file
```

## 🛠️ Development Tips

### Using Selective Staging

Break large changes into smaller commits using selective staging:

```bash
# Stage only specific lines
git add -p

# Stage specific files
git add file1.kt file2.kt
git commit -m "Feature part 1"

git add file3.kt
git commit -m "Feature part 2"
```

### Viewing Changes Before Commit

```bash
# See what will be committed
git diff --cached --stat

# See line counts
git diff --cached --numstat
```

## 🤔 Why This Approach?

### Benefits of Smaller Commits:
- **Easier code review**: Reviewers can focus on specific changes
- **Better git history**: Clear progression of feature development
- **Easier debugging**: `git bisect` is more effective with smaller commits
- **Safer rollbacks**: Can revert specific changes without affecting others
- **Better collaboration**: Reduces merge conflicts

### What Constitutes a "Large" Change:
- **100+ lines** is the default threshold (configurable)
- **Mixed concerns**: Multiple unrelated changes in one commit
- **Refactoring + features**: Should be separate commits

## 🚫 When to Override

You might want to bypass the hook for:
- **Generated code**: Large auto-generated files
- **Initial project setup**: First commit with boilerplate
- **Dependency updates**: Large lock file changes
- **Emergency fixes**: Critical production issues

Use `--no-verify` sparingly and consider breaking the change into smaller commits afterward.
