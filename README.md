# Reading Time Calculator · Java 17

[GitHub Actions](https://github.com/Salavat1994/java-ci-cd-homework/actions/workflows/ci-cd.yml) · [Релизы](https://github.com/Salavat1994/java-ci-cd-homework/releases) · [Workflow](.github/workflows/ci-cd.yml) · [Playbook](ansible/deploy.yml)

## Сборка и запуск

JDK 17+ и Maven: `mvn -B clean verify`. Команда `java -jar target/reading-time-calculator.jar` запускает консольный пример из ДЗ № 1. Для HTTP API добавьте `--server`.

Контейнеры из ДЗ № 2 работают в консольном режиме (ДЗ № 2, [build-4](https://github.com/Salavat1994/java-ci-cd-homework/releases/tag/build-4)). Новая версия по умолчанию запускает HTTP API. Внешних сервисов, базы данных и очередей нет. Доступны модульные тесты и два E2E-сценария по HTTP.

Локальная сборка (Docker, Bash и Python 3):

```bash
docker build -t reading-time:local .
bash ci/test-image.sh reading-time:local
```

[Dockerfile](Dockerfile) компилирует код и выполняет тесты в Maven с JDK 17. В runtime с JRE 17 копируется только JAR. Процесс работает от UID 10001, порт 8080.

### Проверка опубликованной версии

Возьмите номер успешного запуска из Actions (ниже пример для № 7). Для закрытого пакета сначала выполните `docker login ghcr.io -u YOUR_LOGIN` с собственным PAT classic с правом read:packages через запрос пароля. Также можно взять image.tar.gz из соответствующего релиза и вместо pull выполнить `docker load -i image.tar.gz`.

```bash
IMAGE=ghcr.io/salavat1994/java-ci-cd-homework:build-7
docker pull "$IMAGE"
docker run -d --name reading-demo -p 127.0.0.1:18080:8080 "$IMAGE"
curl --retry 10 --retry-connrefused --retry-delay 1 -fsS 'http://127.0.0.1:18080/api/reading-time?words=650&wpm=200'
docker rm -f reading-demo
```

Ответ: `{"minutes":4}`. Скорость 325 даёт 2 минуты, нулевая скорость — HTTP 400. Проверка готовности: GET /health.

## ДЗ № 3. Порядок проверок

1. На push, pull_request и workflow_dispatch параллельно выполняются CodeQL (Java, security-extended), Trivy по CycloneDX (включая транзитивные зависимости и JUnit), Gitleaks по истории Git, unit-тесты и проверка синтаксиса Ansible. Результаты в журналах jobs. В Artifacts сохраняются codeql-summary, dependency-scan, unit-tests и e2e-tests. Находки CodeQL, Gitleaks, HIGH/CRITICAL в SCA и ошибки тестов блокируют публикацию.
2. Джоба docker собирает один образ и запускает через него [E2E](ci/e2e.py). Только push и ручной запуск на main публикуют проверенный образ Linux/amd64 в GHCR. Тег build-N совпадает с номером запуска GitHub Actions. Публикация через встроенный GITHUB_TOKEN.
3. release публикует JAR. verify-image на новой машине скачивает тег из GHCR, проверяет API ещё раз и передаёт точный digest в deploy. Архив образа доступен в релизе.
4. После настройки сервера deploy по SSH применяет [playbook](ansible/deploy.yml) два раза, проверяя HTTP на удалённом сервере после каждого прохода. [Скрипт](ci/deploy.sh) требует changed=0 при повторном выполнении. Ошибка HTTP или SSH завершает задачу с ошибкой. Статус Skipped у deploy означает, что удалённой выкладки не было.

## Настройка отдельной Linux-ВМ

Нужны Linux x86-64 с Docker Engine, OpenSSH, Python 3, python3-requests, доступом к GHCR и свободным портом 18080. Выделите отдельную учебную ВМ и пользователя с доступом к Docker. Членство в группе docker даёт привилегии уровня root. Не используйте рабочий сервер.

1. Добавьте на ВМ только публичный ключ отдельной пары SSH для CI. В консоли ВМ проверьте публичный ключ хоста SSH. Не доверяйте непроверенному результату ssh-keyscan.
2. В GitHub → Settings → Environments создайте production, разрешите деплой только из main. В Environment secrets добавьте DEPLOY_HOST (DNS или IPv4), DEPLOY_USER, DEPLOY_KEY (приватный ключ CI), DEPLOY_KNOWN_HOSTS (проверенная строка known_hosts для этого адреса). DEPLOY_PORT необязателен, по умолчанию 22. Для нестандартного порта формат имени в known_hosts — [host]:port. Значения не записывайте в Git или логи.
3. Для домашней ВМ без публичного SSH можно использовать [Tailscale](https://tailscale.com/docs/integrations/github/github-action). Подключите ВМ, разрешите tag:ci только SSH к этой ВМ, используйте её адрес в сети Tailscale для DEPLOY_HOST и known_hosts. В production добавьте TS_OAUTH_CLIENT_ID и TS_OAUTH_SECRET для OAuth-клиента с тегом tag:ci. В Settings → Secrets and variables → Actions → Variables добавьте переменную репозитория USE_TAILSCALE=true. Для прямого SSH этот шаг не требуется.
4. Установите переменную **репозитория** DEPLOY_ENABLED=true только после настройки. Запустите Actions → Java CI/CD → Run workflow → main. Проверьте два результата в Summary. После успешного запуска на ВМ выполните:

```bash
curl -fsS 'http://127.0.0.1:18080/api/reading-time?words=650&wpm=200'
```

Порт доступен только на самой ВМ. Инвентарь получает значения из окружения контроллера. Проверка ключа сервера включена. Для скачивания используется временная конфигурация Docker и токен с packages:read. Удалите переменную DEPLOY_ENABLED, когда учебная ВМ больше не используется.
