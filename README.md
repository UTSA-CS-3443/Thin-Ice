# Thin Ice! Keep Off!
## Project Description <br>
Thin Ice! Keep Off! is a desktop application that allows students to easily manage group projects through several interfaces that outline group milestones, individual tasks, individual progress within the group, group progress, and more in order to make the completion of a group project more fluid and reduce the issues that come with lack of communication and accountability within these projects.
In other words, it keeps you and your group off the thin ice that is close-approaching deadlines with no product.

#### Key Screens
- **Log-in and Create Account:** Allows users to log in to an account with a username and password, or allows a user to create a new account, generating a new user ID along with it.
- **Main Page**: Allows users to view all groups they are a part of, including the total completion of those groups and the next upcoming milestone. Includes navigation to a selected group's page, as well as the personal overview. Also provides options to join, create, or leave a create.
- **Group Page**: Users can view the selected group member's task completion, total group completion, and group milestone's from this page. The page also allows for the addition, removal, completion, or incompletion of group milestones, and it provides navigation to the personal page or back to the main page.
- **Personal Page**: Users can view their current attributes, including tasks lists for each group they are in or a general, non-affiliated list; total task completion; and the completion they have towards a specific group (the same completion displayed on the group page). Navigating to this page from a specific group opens the group's task list first, while navigating from the main page opens the general task list first. Users may also add, delete, complete, or mark incomplete these tasks, as well edit their username and display name from this page.

All non-log-in pages provide a log-out feature from which the user can return to the log-in page, where all session data is removed.

## Contributors
- Rebecca Broughton
- Milena Harripersad
- Arlyssia Oliver
- Ethan Esquivel

## Instructions to Run the Application
#### Prerequesities:
- Java Development Kit (JDK): Version 21.0.6 or higher 
- Recommended IDE: IntelliJ IDEA with Maven support
- Internet access on the first run to allow Maven to download the required dependencies (not required in later runs)
- Recommended to run on a desktop

#### Installation and Set-Up
1. Clone the GitHub Repository in your desired location using
   ```git clone <repository-url>```
2. Open the project within a project folder in IntelliJ IDEA
3. Go to *File -> Project Structure -> Project* and under the *SDK* directive, you may either: Select JDK 21 (or higher) from already existing configurations, select *Add JDK from Disk* and chose the path in which your JDK configuration is loaded, or select *Download JDK* to install the latest version.
4. Sync dependencies by navigating to the right-hand vertical bar, selecting the blue *m*, and then clicking the reload button in the upper left-hand corner of the newly-opened pane. Maven should automatically load the required dependencies as outlined in the *pom.xml* file.
5. From *Run -> Edit Configurations*, click the plus button and add a new *Application*. Name the new configuration as you wish. Then, in the second field titled *Main class*, select the class *Launcher*. If successful, the play button should light up green regardless of which class you current have open.

#### To Run
1. In the upper right-hand area, press the now-green play button to load the application.
2. You may either log in using the default account with `username` and `password` as the respective attributes or create a new account.
3. Navigate throughout the app as you wish.

Note: If you would like to join a group but do not have the group ID, look at the names of the files within *data/groups*. Group file names are always labeled with their group IDs (with the file descriptor .csv), so you may chose a group ID from the list and join from there.

## UML Diagram
![UML Image](https://drive.google.com/file/d/1Lfnp7XlxFG2xRWmFSNohpjMrEW1NAzFt/view?usp=sharing)

## Known Issues
There is a small chance that a group or user ID that is generated may not be unique, which may interfere with the smoothness of the user experience. Group files are named after their group IDs, as are user files with their user IDs. Because the method used to create new files is the .createNewFile() method, an exception will be thrown if there is an attempt to make a file named after an already existing ID (implying that the ID exists). The exception handling within the code prevents this from crashing the app, but it will force the user to have to attempt to create the user or group again until a non-existent ID can be generated, instead of the method automatically generating a unique ID on the first creation attempt.
The good news is, due to format of these IDs (the character 'g' or 'u' followed by 3 uppercase letters and 3 digits), the chances of this occurring are slim. 


