# Java Selenium UI/API Framework

Maven framework combining Selenium 4 Page Object Model, Cucumber, TestNG, RestAssured, and Allure reporting. The suite currently runs serially; the driver factory uses `ThreadLocal` to support thread-scoped browser instances.

## Run locally

Requires Java 17 or later and Maven.

```shell
mvn -B -Dheadless=true -Dbrowser=chrome clean test
```

Maven writes Allure results to `target/allure-results` and Cucumber reports to `target/cucumber-reports`.

## Run in Jenkins

The root `Jenkinsfile` is for a Windows Jenkins agent with Chrome installed. Configure Jenkins tools named `JDK21` and `Maven`, install the Allure Jenkins plugin, and configure an Allure 2 commandline installation. Create a Pipeline job using **Pipeline script from SCM** and point it to this repository.

The pipeline records JUnit results and publishes the Allure report on the Jenkins build. The current test configuration targets a public demo application; do not use production credentials or publish reports containing sensitive data.
