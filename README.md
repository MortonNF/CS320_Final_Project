**Application Name:** Movie Database Manager

**Description:** This application accesses and displays movie data from a MongoDB Atlas database. It allows CRUD operations to be performed on the data as well.

**Programming Language:** Java
**Language Version:** 23
**MongoDB driver:** 5.15.0
**Database deployment:** Atlas

**Database:** sample_mflix
**Collections:** movies & my_movies
**Dataset Source:** MongoDB sample data

**JSON Document (Example):**
{
  "_id": "MongoDB ObjectId",
  "title": "Inception",
  "year": 2010,
  "genres": [
    "Action",
    "Sci-Fi",
    "Thriller"
  ],
  "directors": [
    "Christopher Nolan"
  ],
  "rating": 8.8
}



**Instructions for Running Program:**

- This program is ran using gradle. You will also need your own MongoDB cluster containing the "sample_mflix" database.

- Once you have downloaded the files you need to compile and build the program. On Windows command terminal or Powershell enter the following command:

**./gradlew.bat clean build**

- At this point you need to set your MONGODB_URI variable to allow the application to access the database. Set your $env variable with the following line

**$env:MONGODB_URI="mongodb+srv://<db_username>:<db_password>@<cluster-address>/?retryWrites=true&w=majority"**

- I recommend using my MongoDBConnectionTest class to test your connection to the database. You should see a successful connection message followed by five movies proving your connection.

**./gradlew.bat testMongoConnection**

- Finally to launch the application you will enter the following command to your terminal

**./gradlew.bat run**



**Explanation of Application Features:** The program is separated into two tools, the "Browse Movies" view and the "Manage Movies" tool.

"Browse Movies" utilizes the "movies" collection of the database to demonstrate filtering data by field, selected in the filter-drop-down menu to the left of the search box. You can then specify your search via an entry in the search box. If you have searched something and then press "clear" then the database will load once again.

"Manage Movies" utilizes the "my_movies" collection, which is a custom collection that is intended to demonstrate CRUD operations. 

Pressing the CREATE button will open a pop-up button where you supply the details about the movie. 

Pressing READ will refresh the page to reflect the database in the event that a new document is manually added on the website.

Pressing the UPDATE button AFTER select a movie with your mouse from the table will open an identical pop-up button to the CREATE button which allows you to edit the details of your chosen movie.

Pressing the DELETE button AFTER selecting a movie with your mouse from the table will delete that document from the collection.

All CRUD operations, minus the READ, will be reflected on the online database.


**AI Use Disclosure:** I used ChatGPT to help me build the application since I have never previously used JavaFX. It helped mainly with the Movie_App.java, and with troubleshooting other issues, usually related to JavaFX library items in my other classes.