# First upload with GitHub Desktop

1. [Create a GitHub account](https://github.com/signup), verify your email and save your recovery details privately.
2. Install [GitHub Desktop](https://desktop.github.com/), sign in through your browser and set your commit name and email. Use your GitHub private email if preferred.
3. Choose File → Add local repository and select the Android project folder containing settings.gradle.kts. Git is already initialized on main. Select PawsMap, not Group Project. If Desktop cannot find a repository, check the folder path.
4. In Changes, inspect the files. Include the Gradle wrapper and README. Keep local.properties, keys, passwords, signing files, build output and personal documents out. Verify app/local-team is excluded.
5. Enter a summary such as “Add Android map, reporting form and About screen” and click Commit to main if there are uncommitted changes.
6. Click Publish repository, use PawsMap as the name, uncheck Keep this code private and confirm. Open View on GitHub and check the app folder is present and local.properties is absent.
7. Test the About link to https://github.com/mafifikmal/PawsMap after publishing.
8. On GitHub, open repository Settings → Collaborators and invite each teammate by username. Give your lecturer access if required. Each teammate should clone the repo, use their own account, fetch and pull before working, then commit and push their own code. Keep the PHP and database schema in a separate server folder later. Never commit real credentials.

[GitHub account help](https://docs.github.com/en/get-started/start-your-journey/creating-an-account-on-github) · [Desktop guide](https://docs.github.com/en/desktop/adding-and-cloning-repositories/adding-an-existing-project-to-github-using-github-desktop)


