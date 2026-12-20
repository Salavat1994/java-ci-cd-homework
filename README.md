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

## Docker и GitHub Container Registry (домашняя работа № 2)

[Dockerfile](Dockerfile) собирает и тестирует Java-проект в Maven с JDK 17.
В финальный образ с JRE 17 копируется только JAR. Процесс работает от UID 10001.

### Локальная проверка

Запустите Docker и выполните из корня репозитория:

```bash
docker build -t reading-time-calculator:local .
docker run --rm reading-time-calculator:local
```

Контейнер выводит `Reading time: 4 minutes` и завершается с кодом 0.
Это консольное приложение, открывать порт не требуется.

### Как формируется версия

После push в main джоба `docker` ждёт успешного `build`, затем выполняет
`docker build -t`, проверяет локальный образ и отдельной командой `docker push --platform linux/amd64`
публикует его в GHCR. Тег `build-N` совпадает с тегом GitHub Release.
N — номер запуска Java CI/CD. У каждого нового запуска свой номер.
Авторизация в Actions выполняется через встроенный GITHUB_TOKEN.

На отдельной машине `verify-image` скачивает образ, проверяет запуск и прикрепляет
архив образа к релизу. [Журнал запусков](https://github.com/Salavat1994/java-ci-cd-homework/actions/workflows/ci-cd.yml).

### Запуск из GHCR

Ниже приведён пример для сборки № 4. Для другой версии замените `build-4`
на тег нужного [релиза](https://github.com/Salavat1994/java-ci-cd-homework/releases).

```bash
docker pull ghcr.io/salavat1994/java-ci-cd-homework:build-4
docker run --rm ghcr.io/salavat1994/java-ci-cd-homework:build-4
```

Если пакет закрыт, нужен доступ к нему. Выполните `docker login ghcr.io -u YOUR_LOGIN`
и введите свой GitHub PAT (classic) с правом `read:packages` в запросе пароля.
Не записывайте секрет в команду или файлы проекта.

### Проверка без учётных данных GHCR

Скачайте `image.tar.gz` из раздела Assets [релиза build-4](https://github.com/Salavat1994/java-ci-cd-homework/releases/tag/build-4).
В каталоге с архивом выполните:

```bash
docker load -i image.tar.gz
docker run --pull=never --rm ghcr.io/salavat1994/java-ci-cd-homework:build-4
```

Архив содержит тот же Linux/amd64 образ, который проверочная джоба скачала из GHCR.
