/*
Android Development Practice Answers
Sections:
1. Introduction to Android Studio
2. Introduction to Git and GitHub
3. Activity, Fragments, and Navigation
*/

fun main() {
    println("Android Development Practice Answers")
}


// ==================================================
// Section 1 - Introduction to Android Studio
// ==================================================

/*
1. Android Studio is Google's official IDE for Android app development.
   It combines four core things: the code editor, Android SDK tools,
   a visual layout editor, and build/debug/testing tools.

2. Common reasons developers love Android Studio:
   - Smart code support makes it easier to write and understand Kotlin/Java.
   - The emulator allows apps to be tested without a physical phone.
   - Android Studio includes debugging and profiling tools for finding
     crashes, slow code, and memory problems.

3. Installation steps:
   1. Download Android Studio from the official Android developer website.
   2. Run the installer.
   3. Select and install the Android SDK and required components.
   4. Start Android Studio and finish the setup wizard.
   Recommended: at least 8 GB RAM and 10 GB of free disk space.

4. In the New Project wizard, configure at least:
   - Project name
   - Package name
   - Save location
   - Programming language
   - Minimum Android API level
   Also select a starting project template.

5. Main Android Studio zones:
   - Menu/Toolbar: runs common project, build, run, and navigation actions.
   - Project panel: displays project files and folders.
   - Editor: displays and edits source files, XML, Gradle files, and so on.
   - Design/Preview panel: shows XML layouts and Jetpack Compose previews.
   - Tool windows: provide views such as Logcat, Git, Project, and Terminal.
   - Status bar: shows build progress, project status, and useful shortcuts.

6. In Android view:
   - manifests: contains AndroidManifest.xml.
   - kotlin+java: contains Kotlin/Java source packages and test sources.
   - res: contains resources such as layouts, strings, images, colors,
     drawables, menus, and other XML resources.

7. Basic completion suggests common or available items in the current context.
   Smart completion is more specific and considers expected types and the
   surrounding code, producing more relevant suggestions.

8. A breakpoint pauses execution at a chosen line. In Debug mode, you can
   inspect variables, evaluate expressions, step through code, and continue
   one line or method at a time. Run mode simply executes the app normally.

9. Key tool windows include:
   - Project: Alt+1
   - Logcat: Alt+6
   - Terminal: Alt+F12
*/


// ==================================================
// Section 2 - Introduction to Git and GitHub
// ==================================================

/*
10. Version control tracks changes to project files over time.
    It lets a team:
    - view previous versions,
    - collaborate without losing changes,
    - return to an earlier working state.

11. Git is the version-control system installed locally on a computer.
    It manages commits, branches, merges, and repository history.
    GitHub is an online hosting and collaboration service for Git
    repositories. It adds pull requests, issues, reviews, and project tools.

12. Set Git identity once on a new machine:
*/

// git config --global user.name "Your Name"
// git config --global user.email "you@example.com"

/*
13. git init starts a new local Git repository in the current folder.
    Use it for a brand-new local project.

    git clone <url> downloads an existing remote repository and creates
    a local copy. Use it when a project already exists on GitHub.

14. Core Git workflow:
    1. git add <file> - prepare selected changes for the next commit.
    2. git commit -m "message" - save a snapshot of staged changes.
    3. git push - upload commits to the remote repository.
    4. git pull - download and integrate remote changes.

15. Connect and synchronize a local repository:
*/

// git remote add origin https://github.com/username/repository.git
// git push -u origin main
// git pull origin main

/*
16. Create and switch to a new branch:
*/

// git switch -c feature/login

/*
17. HEAD is the version from the branch you currently have checked out.
    The other section is the version from the branch being merged.
    Read the surrounding code, keep the correct combined result, delete all
    conflict markers, stage the resolved file with git add, and only then
    create the merge commit.

18. To change the latest commit message on a shared branch, first amend it:
*/

// git commit --amend -m "Correct commit message"

/*
    Then force-update that branch without losing other team commits:
*/

// git push --force-with-lease

/*
    Do this carefully and coordinate with teammates because it rewrites history.

19. Squash the last three commits:
    1. Run git rebase -i HEAD~3.
    2. Leave the first commit as "pick".
    3. Change the next two lines to "squash".
    4. Save and close the editor.
    5. Combine and edit the commit message.
    6. Force-update the branch with:
*/

// git push --force-with-lease

/*
20. Git LFS stores large binary files outside normal Git history and keeps
    pointer files in the repository. A package registry is better when a large
    library or .aar file is a reusable dependency. These options reduce clone
    size and keep repository history faster than committing a 40 MB .aar
    directly.

21. A reviewer examines the code, tests, and design and submits feedback.
    An assignee is responsible for moving the pull request or issue forward.
    A pull request can have reviewers and assignees at the same time.

22. Labels categorize issues or pull requests, such as bug or enhancement.
    Milestones group work toward a target, such as "Week 3 Release".
    Projects provide flexible boards and views for planning and tracking work
    across several issues and pull requests.

23. Add this to the pull request description:
*/

// Closes #42
// Closes #17

/*
24. The GitHub CLI can:
    - create, review, or close pull requests;
    - create or manage issues;
    - run or inspect GitHub Actions workflows;
    - view repositories.
    Open a pull request from the current branch:
*/

// gh pr create --base main --head feature/login


// ==================================================
// Section 3 - Activity, Fragments, and Navigation
// ==================================================

/*
25. Typical lifecycle callbacks when an Activity opens, is backgrounded,
    and returns, with no destruction:

    onCreate()
    onStart()
    onResume()
    onPause()
    onStop()
    onRestart()
    onStart()
    onResume()

26. Fragment callbacks without direct Activity equivalents include:
    - onAttach(): runs when the Fragment connects to its host.
    - onCreateView(): creates and returns the Fragment's layout.
    - onViewCreated(): runs after onCreateView(), so views are ready for setup.
    - onDestroyView(): releases references to views that have been removed.

27. Fragments usually have a smaller memory footprint because they reuse the
    same host Activity and do not create an entirely new Android component.
    They also share the Activity's window and resources.

28. Fragments remain inside one Activity, so the app can replace or animate
    only part of the screen while preserving the rest of the UI. Switching
    Activities replaces the whole screen and creates more lifecycle and
    navigation overhead.

29. On a tablet, a master-detail layout can show a list of items on the left
    and the selected item details on the right. Selecting an item updates the
    detail Fragment instead of opening a new screen.

30. The Navigation Component manages fragment and activity destinations,
    back stack behavior, argument passing, deep links, and toolbar integration.
    Navigation paths are defined visually or directly in a nav_graph.xml file.

31. Add these dependencies to the app module's build.gradle:
*/

/*
dependencies {
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")
}
*/

/*
The Safe Args plugin generates type-safe classes and methods for passing
arguments between destinations.

32. In nav_graph.xml:
    - startDestination identifies the first destination shown.
    - <fragment> declares a destination, with its name and layout.
    - <action> defines navigation from one destination to another.

33. A NavHost displays destinations from a navigation graph and manages
    which destination is currently visible. Inside activity_main.xml, it is
    commonly implemented with:
*/

/*
<androidx.fragment.app.FragmentContainerView
    android:id="@+id/navHostFragment"
    android:name="androidx.navigation.fragment.NavHostFragment"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    app:defaultNavHost="true"
    app:navGraph="@navigation/nav_graph" />
*/

/*
34. Navigate without Safe Args:
*/

// findNavController().navigate(R.id.action_currentFragment_to_detailFragment)

/*
Navigate with Safe Args, if the action passes no arguments:
*/

// val action = CurrentFragmentDirections
//     .actionCurrentFragmentToDetailFragment()
// findNavController().navigate(action)

/*
35. Declare a string argument in nav_graph.xml:
*/

/*
<argument
    android:name="itemId"
    app:argType="string" />
*/

/*
Navigation with Safe Args:
*/

/*
val action = ListFragmentDirections
    .actionListFragmentToDetailFragment(itemId = "item-123")
findNavController().navigate(action)
*/

/*
Read it inside DetailFragment:
*/

// import androidx.navigation.fragment.navArgs

// class DetailFragment : Fragment() {
//     private val args: DetailFragmentArgs by navArgs()
//
//     override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//         super.onViewCreated(view, savedInstanceState)
//         val itemId = args.itemId
//     }
// }

/*
36. Connect a toolbar to the NavController:
*/

// val navController = findNavController()
// toolbar.setupWithNavController(navController)

/*
In the Activity, override onSupportNavigateUp() to delegate Up navigation:
*/

/*
override fun onSupportNavigateUp(): Boolean {
    val navController = findNavController(R.id.navHostFragment)
    return navController.navigateUp() || super.onSupportNavigateUp()
}
*/

/*
This integration lets the Up button and system back behavior follow the
navigation graph and back stack.

37. A <deepLink> lets an external link or URI open a specific destination.
    For example:
*/

/*
<deepLink app:uri="myapp://detail/item-123" />
*/

/*
Opening myapp://detail/item-123 launches the app or moves it to that detail
destination, as if the user navigated there inside the app.
*/