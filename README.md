# Bike Repair Shop Manager

Bamlak Bekele | CSC 223

This Java console app demonstrates how a small bike shop can add and find repair tickets, move a ticket through its repair status, remove a record, list the remaining tickets, and get counts by status. Tickets are held in memory for the duration of the run.

## Run the application

With JDK 17 installed, run these commands in PowerShell from the project folder.

```powershell
javac -d out src/bikeshop/*.java
java -cp out bikeshop.BikeRepairShop
java -cp out bikeshop.BikeRepairShop 102
java -cp out bikeshop.BikeRepairShop --queue
java -cp out bikeshop.BikeRepairShop --index
java -cp out bikeshop.BikeRepairShop --tree
java -cp out bikeshop.BikeRepairShop --search 104
java -cp out bikeshop.BikeRepairShop --search 999
java -cp out bikeshop.BikeRepairShop --sort date
java -cp out bikeshop.BikeRepairShop --sort id
```

The no-argument run demonstrates all six collection operations with sample tickets. Pass a positive ticket ID for an indexed lookup. Use `--index` to see a hit, miss, duplicate, update, and removal. Use `--queue` to see waiting routine repairs start in arrival order. The sample data is recreated each time the program starts.

Use `--search` to compare sequential and binary lookup. Use `--sort date` or `--sort id` to compare insertion and merge sort on copies of the same ticket records.

Use `--tree` to view the ordered ticket tree, test a lookup, show all three traversals, and remove a ticket.

## Reproduce the performance experiments

```powershell
java -cp out bikeshop.TicketPerformance
```

The runner prints raw comparison counts. See the [search and sort notes](docs/search-and-sort.md) for the method, charts, and results.

Compare the ID index with a sequential scan.

```powershell
java -cp out bikeshop.TicketLookupPerformance
```

See the [ticket ID index notes](docs/ticket-id-index.md) for the measurement method, chart, and raw results.

Compare unbalanced and median-first ticket trees.

```powershell
java -cp out bikeshop.TicketTreePerformance
```

See the [ordered ticket tree notes](docs/ordered-ticket-tree.md) for the design, chart, and raw counts.

## Run the tests

Download [JUnit Platform Console Standalone 1.11.4](https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar) and set `$junit` to the full path of the jar. Compile the app first.

```powershell
$junit = 'C:/path/to/junit-platform-console-standalone-1.11.4.jar'
javac -cp "out;$junit" -d out test/bikeshop/*.java
java -jar $junit execute --class-path out --scan-class-path --disable-ansi-colors
```

See the [class diagram](docs/domain-model.md), [requirements](docs/requirements.md), [collection design and operation costs](docs/collection-design.md), and [routine repair queue](docs/routine-repair-queue.md).
