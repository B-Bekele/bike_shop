# Bike Repair Shop Manager

Bamlak Bekele, CSC 223

This is a small console app for tracking bike repairs and starting the next job. The sample tickets are recreated each time it runs.

## Run it

Use Java 17. From the project folder in PowerShell:

```powershell
javac -d out src/bikeshop/*.java
java -cp out bikeshop.BikeRepairShop
java -cp out bikeshop.BikeRepairShop --priority
java -cp out bikeshop.BikeRepairShop --graph 3 6
```

Run with a ticket ID for a lookup. Other demos are `--queue`, `--index`, `--tree`, `--search 104`, and `--sort date` (or `--sort id`).

The graph demo shows the repair steps on ticket #101. Run `--graph` on its own or give it a start and end step ID, such as 3 and 6.

## Run the tests

Set `$junit` to the path of [JUnit Platform Console 1.11.4](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar).

```powershell
javac -cp "out;$junit" -d out test/bikeshop/*.java
java -jar $junit execute --class-path out --scan-class-path
```

[Requirements](docs/requirements.md) · [Class diagram and design](docs/design.md) · [Benchmark commands, results, and charts](docs/benchmarks.md)
