# BankingLab reference app

Open the BankingLab folder in VS Code. The completed app is in `reference`.
The four exercises and HTTP examples are in `cases`. The app uses Java 21,
Spring Boot and an embedded H2 database. No separate database is required.

## Build in PowerShell

Open a terminal at the repository root. On the original machine the project is
at `D:\springboot_caseStudies\BankingLab`. Use your own JDK 21 path if different.

```powershell
Set-Location .\reference
$env:JAVA_HOME = 'C:\Program Files\JetBrains\IntelliJ IDEA 2024.2\jbr'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd -version
.\mvnw.cmd clean package
```

Check that Maven reports Java 21 and the build ends with BUILD SUCCESS.
The first build needs internet access. The wrapper scripts and
`.mvn/wrapper/maven-wrapper.properties` download Maven 3.9.11.
Keep these files with `pom.xml`, `src/main` and `src/test`.

## Run and verify

From the same terminal in `reference`, start the packaged application.

```powershell
java -jar .\target\banking-reference-1.0.0.jar --server.port=8083
```

Open the [Banking API lab](http://127.0.0.1:8083/practice.html) and select
a case. Click **Send request**, then **Next step** to continue. For a quick
check in another PowerShell window, run the following command.

```powershell
curl.exe -i http://127.0.0.1:8083/instruments
```

Expect HTTP 200 and an empty list on a fresh database. The [case files](cases/)
also target port 8083. Use the IDs returned by the POST requests.

Press Ctrl+C in the server terminal to stop it before rebuilding.
Restarting clears the in-memory data. If port 8083 is busy, identify its
owner before starting another instance.

```powershell
Get-NetTCPConnection -LocalPort 8083 -State Listen | Select-Object OwningProcess
```
