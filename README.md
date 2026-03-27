# Introduction

This project is a standalone application with a simple HTTP API using the libraries commonly used in the Dragos Platform
microservices.

Before starting, you may want to read up a little on...

1. [Kotlin](https://kotlinlang.org), the Java-interoperable language used for the production code
2. [Ktor](https://ktor.io/), a Kotlin-native web services framework
3. [Kotest](https://kotest.io/), a Kotlin-native test framework
4. [Gradle](https://gradle.org/), the JVM build system of choice

# IDE

You are free to use any IDE you'd like, but an up-to-date version of IntelliJ Community Edition supports Kotlin, Gradle,
and Kotest with ease.

# Build

From the root of the repository run `./gradlew clean build` (Mac/Linux) or `gradlew.bat clean build` (Windows) to build
the project. This will download the correct version of Gradle to a cache in your home directory and execute the `clean`
and `build` tasks. Note that until the bugs in the project are fixed, the build will fail during the `test` task.

# Assignment Instructions

Perform each task in its own branch (you can branch off another branch if desired). Upon finishing each task, submit a
pull request in GitHub with Taylor and Eric as reviewers.

### Tasks

1. **Fix a bug where a new customer is being created even when the requester has insufficient privileges.**
   - Each of the "try to create with..." tests will pass when this is fixed.

2. **Fix a bug where new customers are being created with duplicate IDs.**
   - The "create many" test will pass when this is fixed.

3. **Implement caching to improve performance when getting privileges for an auth token.**
   - When implemented, the "create many" test should complete in a few seconds.

4. **Bonus: Implement an alternate CustomerRepository that persists customers data.**
   - Can be to flat file(s), a database, etc.

### Hints

If you get stuck for a while on a bug fix and need a point in the right direction,
[Taylor Becker](mailto:tbecker@dragos.com?subject=[Dragos%20Backend%20Interview]) or
[Eric Brzezenski](mailto:ebrzezenski@dragos.com?subject=[Dragos%20Backend%20Interview]) can provide hints.
