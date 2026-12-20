# java-ci-cd-homework — Reading Time Calculator

Учебное консольное приложение на Java 17. Вычисляет время чтения по количеству слов и скорости чтения, округляя результат вверх до целой минуты.

## Локальная сборка

Требования: JDK 17+ и Maven.

```bash
mvn clean verify
java -jar target/reading-time-calculator.jar
```

Пример результата: `Reading time: 4 minutes` (650 слов при скорости 200 слов/мин).

## CI/CD

Workflow: [.github/workflows/ci-cd.yml](.github/workflows/ci-cd.yml).

- Каждый push и pull request, а также ручной запуск: компиляция, JUnit-тесты, сборка и проверка JAR.
- Maven-зависимости кэшируются с помощью `actions/setup-java`.
- JAR сохраняется в артефактах запуска на 30 дней.
- При успешном push в main готовый JAR также публикуется в GitHub Releases. Это доставка версии приложения без отдельного сервера.

Открыть [Actions](https://github.com/Salavat1994/java-ci-cd-homework/actions) или [Releases](https://github.com/Salavat1994/java-ci-cd-homework/releases).

## Проверка автоматического запуска

Изменение README без изменения `pom.xml` позволяет повторно запустить сборку и проверить восстановление Maven-кэша.
