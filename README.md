# Thin Ice! Keep Off!
## Project Description <br>
Thin Ice! Keep Off! is a desktop application that allows students to easily manage group projects through several interfaces that outline group milestones, individual tasks, individual progress within the group, group progress, and more in order to make the completion of a group project more fluid and reduce the issues that come with lack of communication and accountability within these projects.
In other words, it keeps you and your group off the thin ice that is close-approaching deadlines with no product.

##### Key Screens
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

## How to run the Application
#### Requirements to Run:


## Known Issues
There is a small chance that a group or user ID that is generated may not be unique, which may cause some exceptions or logical errors related to file creation and writing that might interfere with the smoothness of the user experience. However, due to format of these IDs (the character 'g' or 'u' followed by 3 uppercase letters and 3 digits), the chances of this occurring are slim. Additionally, there is error handling in the case that the .createNewFile() method (the method used to make the file) returns false in anyway, such as in the instance of a file already existing.

## UML Diagram

