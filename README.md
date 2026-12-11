> **disky+** is a fork of [disky](https://github.com/newhinton/disky) by Felix Nüsse (GPLv3).
> It adds an optional deep scan of `Android/data` and `Android/obb` (see, delete and copy out files that Android 11+ hides from normal apps).
> **The deep scan needs [Shizuku](https://shizuku.rikka.app/)** installed and running. Without it disky+ behaves like disky, so if you don't want Shizuku, use the original [disky](https://f-droid.org/packages/de.felixnuesse.disky).
> App ID: `com.francisyzy.diskyshizuku`. Limitation: each app's private storage (`/data/data/<app>`) still shows only as a total; only root can look inside.
> Shizuku is a separate project by RikkaApps; disky+ is not affiliated with it.

<div align="center">
<p><img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="100"></p>

---
# disky+
### Find your biggest diskspace thieves!

---

[![license: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg)](https://github.com/francisyzy/disky-shizuku/blob/master/LICENCE) [![GitHub release](https://img.shields.io/github/v/release/francisyzy/disky-shizuku?include_prereleases)](https://github.com/francisyzy/disky-shizuku/releases/latest)

</div>

-----------
A filesystem analyzer that can show you the usage of your storage, plus a Shizuku-powered deep scan of `Android/data` and `Android/obb`.

Project page: [blog.francisyzy.com/disky-plus](https://blog.francisyzy.com/disky-plus/)

Based on [disky](https://github.com/newhinton/disky) by Felix Nüsse ([project page](https://felixnuesse.de/disky)). All credit for the original app goes to them; please report bugs in the Shizuku features [here](https://github.com/francisyzy/disky-shizuku/issues), not upstream.
<br/>
<br/>

Screenshots
-----------

<table align="center">
  <tr style="border:none">
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="180vh" />
    </td>
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="180vh" />
    </td>
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="180vh" />
    </td>
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="180vh" />
    </td>
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" width="180vh" />
    </td>
    <td style="border:none">
      <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="180vh" />
    </td>
  </tr>
</table>




Features
--------

- **Fast** Even larger devices can be scanned in mere seconds!
- **Multi Storage** All your local filesystems are supported!
- **Material You** Fits your device's theme!

Installation
------------
Grab the [latest version](https://github.com/francisyzy/disky-shizuku/releases/latest) of the signed APK and install it on your phone.


Developing
------------

You should first make sure you have cloned this repository:


```sh
git clone https://github.com/francisyzy/disky-shizuku

```


You can then build the app normally from Android Studio or from CLI by running:

```sh
# build
./gradlew assemble

```


Contributing
------------
See [CONTRIBUTING](./CONTRIBUTING.md)

Anyone is welcome to contribute and help out. However, hate, discrimination and racism are decidedly unwelcome here. If you feel offended by this, you might belong to the group of people who are not welcome. I will not tolerate hate in any way.


About this app
-----------------
### License
This app is released under the terms of the [GPLv3 license](https://github.com/francisyzy/disky-shizuku/blob/master/LICENCE). 

### Libraries
- [AppIntro](https://github.com/AppIntro/AppIntro) - This library is responsible for the easy-to-use introduction to the app!
- [Lottie](https://github.com/airbnb/lottie-android) - This library makes the fancy animation possible!
- [Shizuku](https://github.com/RikkaApps/Shizuku-API) - Powers the deep scan of Android/data and obb!
- [Undraw](https://undraw.co/) - Not really a library, but without Undraw's Images, this app wouldn't be the same!

Thanks to all of them! 
