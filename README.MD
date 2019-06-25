# Android App - Christmas Bags

Christmas Bags is an app created so people can share gifts during Christmas time. It aims to provide a way for people who don't have close relatives/friends not to be "alone" and to those who want to help less-favoured children get a gift during Christmas period.

The app works as a bridge to put these people in communication with each other, allowing them to arrange meetings, gift exchange dates etc.

## Data Structure

This app currently uses the following data structure:

```bash
bags
|__ bag
    |__ name
    |__ age
    |__ gender
    |__ shoeSize
    |__ shirtSize
    |__ pantsSize
    |__ toy

users
|__ user
    |__ owner (own bag key)
    |__ guardian (guarding bag key)
```

There databse also holds config information for the app in the following structure:

```bash
config
|__ general
    |__ (properties)
```

## Technology

This app currently uses the following technology:
* [Android Jetpack Data Binding](https://developer.android.com/topic/libraries/data-binding)
* [Android Jetpack LiveData](https://developer.android.com/topic/libraries/architecture/livedata)
* [Android Jetpack ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
* [Android Navigation](https://developer.android.com/guide/navigation)
* [Facebook Shimmer](https://github.com/facebook/shimmer-android)
* [Google Material Components for Android](https://material.io/develop/android/docs/getting-started)
* [Google Firebase Firestore](https://firebase.google.com/docs/firestore)

## Author

App developed by [Leonardo Vinagre](https://gitlab.com/lvinagre)

## License & Policy

This project is licensed under the [MIT License](./LICENSE.MD).

If you are looking for the App Privacy Policy, you can check it [here](https://lvinagre-portfolio.herokuapp.com/projects/policies/ChristmasBags).

## Acknowledgments

This project uses icons from [Icons8](https://icons8.com) to provide a greater UX.