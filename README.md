\# 🚀 SpaceTrack



SpaceTrack — ғарыш саласындағы соңғы жаңалықтарды оқуға,

сақтауға және бақылауға арналған Android мобильді қосымшасы.



\## 👨‍💻 Developers



\- Тастемир Али

\- Суйер Думан

\- Университет: Astana International University

\- Жоба түрі: Жұптық жұмыс

\- Платформа: Android

\- Бағдарламалау тілі: Kotlin



\## 🎯 Жобаның мақсаты



Пайдаланушыларға ғарыш саласындағы соңғы жаңалықтарды

жылдам алуға, қызықты мақалаларды сақтауға және

интернетсіз сақталған ақпаратты оқуға мүмкіндік беру.



\## 📱 Негізгі функциялары



\- Ғарыш жаңалықтарын API арқылы алу

\- Жаңалықтардың суреттерін көрсету

\- Мақалалардың сипаттамасын оқу

\- Мақалаларды таңдаулыларға сақтау

\- Интернетсіз сақталған мақалалардың сипаттамасын оқу

\- Жаңалықтарды автоматты түрде фондық жаңарту

\- Қазақша және ағылшынша интерфейс

\- Жаңалықтарды қазақшаға аудару мүмкіндігі

\- Заманауи қараңғы интерфейс

\- Интернет және сервер қателерін өңдеу

\- Жаңалықтарды қолмен жаңарту



\## 🛠 Technologies



| Technology | Purpose |

|---|---|

| Kotlin | Programming language |

| Jetpack Compose | User interface |

| Retrofit | REST API |

| Room | Local database |

| WorkManager | Background synchronization |

| Coroutines | Asynchronous operations |

| StateFlow | State management |

| Navigation Compose | Screen navigation |

| Coil | Image loading |

| DataStore | Language preferences |

| JUnit | Automated testing |

| LeakCanary | Memory leak detection |



\## 🌐 API



Spaceflight News API v4



https://api.spaceflightnewsapi.net/v4/



Қосымша ғарыш саласындағы жаңалықтарды REST API

арқылы алады және Room деректер қорына сақтайды.



\## 🏗 Architecture



MVVM + Repository Pattern



\- UI Layer

\- ViewModel

\- Repository

\- Retrofit API

\- Room Database

\- Background Worker



\## 📂 Project Structure



&nbsp;   SpaceTrack/

&nbsp;   ├── app/

&nbsp;   │   ├── src/

&nbsp;   │   │   ├── main/

&nbsp;   │   │   │   ├── data/

&nbsp;   │   │   │   ├── ui/

&nbsp;   │   │   │   ├── translation/

&nbsp;   │   │   │   ├── worker/

&nbsp;   │   │   │   └── MainActivity.kt

&nbsp;   │   │   ├── test/

&nbsp;   │   │   └── androidTest/

&nbsp;   ├── gradle/

&nbsp;   └── README.md



\## 🧪 Testing



| Test | Result |

|---|---|

| RepositoryTest | 11/11 Passed |

| RoomDatabaseTest | 6/6 Passed |

| Android Studio Profiler | Monitored |

| LeakCanary | 0 Distinct Leaks detected |



Тестілеу Android Studio және Pixel 5 эмуляторы

арқылы жүргізілді.



\## 🔒 Error Handling



\- No internet connection

\- Connection timeout

\- Server error

\- Empty API response

\- Local database caching



Интернет байланысы болмаған жағдайда қосымша

Room деректер қорында сақталған ақпаратты көрсетеді.



\## 📥 Installation



1\. Clone this repository.

2\. Open the project in Android Studio.

3\. Synchronize Gradle.

4\. Select an Android emulator or physical device.

5\. Run the application.



\## 🤖 AI Declaration



ChatGPT was used for technical guidance, code generation,

debugging, explanations and test preparation.



The project was developed as a pair assignment.

AI-generated code was integrated and tested in Android Studio.



\## 👥 Authors



\- Али Тастемир

\- Суйер Думан



Astana International University



\## 📌 Project



SpaceTrack — Academic Android Development Project.



🚀 Explore Space. Stay Informed.

