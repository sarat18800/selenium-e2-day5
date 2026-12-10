# Selenium E2 Day 5 - Mobile Automation (Appium) + DB Connectivity

UI: https://www.saucedemo.com    API: https://restful-booker.herokuapp.com
DB: embedded H2 over JDBC (no server needed)    Mobile: Appium + Android device/emulator

## Import
IntelliJ > File > Open > select this folder (pom.xml). Wait for Maven. Java 17+, Chrome.
Mobile demo additionally needs: Node.js, Appium server, Android SDK/emulator or a real phone.

## Execute
| What | IntelliJ | Maven |
|---|---|---|
| Everything runnable here (Cucumber + API + JDBC DB tests) | right-click testng.xml > Run | mvn test |
| DB tests only | right-click DbJdbcTest.java > Run | mvn test -Dgroups=db |
| UI + DB validation feature | right-click db_validation.feature > Run (needs plugin) | mvn test "-Dcucumber.filter.tags=@db" |
| Mobile (Appium) test | right-click testng-mobile.xml > Run | mvn test -Dsuite=testng-mobile.xml |
| By tag | - | mvn test -Dcucumber.filter.tags="@smoke" |
| Headless / fast | - | mvn test -Dheadless=true -Ddemo.delay=0 |

## Mobile prerequisites (for testng-mobile.xml only)
1. Install Appium: `npm i -g appium` then `appium driver install uiautomator2`
2. Start server: `appium --port=4723`
3. Start an Android emulator (or connect a phone with Developer options + USB debugging)
4. Check `mobile.*` keys in `src/main/resources/config/qa.properties`, then run the mobile suite

## Report
target/cucumber-reports/cucumber.html (right-click > Open In > Browser). Logs: logs/automation.log

## Structure (Day 5 additions over Day 3 base)
- db/DBUtils ................ JDBC helper: connect, insert, query, update, delete (H2)
- tests/db/DbJdbcTest ....... plain JDBC CRUD tests (no browser)
- features/db_validation .... end-to-end: UI login + DB validation in one scenario
- mobile/MobileDriverFactory  Appium Capabilities (UiAutomator2) -> AndroidDriver
- tests/mobile/FirstAppiumTest  first mobile test: open Settings app, verify title
- testng-mobile.xml ......... mobile-only suite (NOT in default mvn test)
