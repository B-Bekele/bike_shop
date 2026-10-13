# Bike Repair Shop Manager

Bamlak Bekele | CSC 223

Bike Repair Shop Manager is a Java console project for a small bike shop. The front desk can look up a sample repair ticket by its number and see what the bike came in for and whether it’s ready for pickup. Ticket intake and repair scheduling are planned for later milestones.

## Run the application

With JDK 17 installed, run these commands in PowerShell from the project folder. With no ticket ID, the program looks up sample ticket 102.

```powershell
javac -d out src/bikeshop/*.java
java -cp out bikeshop.BikeRepairShop 102
java -cp out bikeshop.BikeRepairShop 999
```

## Run the tests

Download [JUnit Platform Console Standalone 1.11.4](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar) and set `$junit` to the full path of the jar. Run the application compile command above first.

```powershell
$junit = 'C:/path/to/junit-platform-console-standalone-1.11.4.jar'
javac -cp "out;$junit" -d out test/bikeshop/*.java
java -jar $junit execute --class-path out --scan-class-path --disable-ansi-colors
```

The source is in `src/bikeshop/` and the JUnit tests are in `test/bikeshop/`. The [requirements](docs/requirements.md) and [baseline and performance plan](docs/baseline-and-performance.md) describe the current lookup and the rest of the planned workflow.
