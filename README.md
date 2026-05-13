[![Latest Release](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/-/badges/release.svg)](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/-/releases) 
[![coverage report](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/badges/develop/coverage.svg)](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/-/commits/develop) 
[![pipeline status](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/badges/develop/pipeline.svg)](https://szofttech.inf.elte.hu/szofttech-c-2026/group-07/lost-in-transportation/-/commits/develop) 

![screenshot](assets/wiki/readme_banner.png)
# Welcome to Lost in Transportation

An isometric transport logistics game built with Java libGDX.

## Build roads and stations!
![Road building](assets/wiki/roadbuilding_demo.gif) 

## Buy vehicles and deliver goods!
![Bus route](assets/wiki/bus_route_demo.gif)

The game takes place on a 2.5D top-down map, which contains cities, industrial facilities, the road network connecting them, and terrain objects. The player can build roads, place stops on the road network, purchase road vehicles, define routes, and use them to transport goods and/or passengers. The game runs in real time, but the passage of time can be accelerated.
The goal of the game is for the player to organize road freight and passenger transport between cities and industrial facilities by purchasing vehicles and creating routes in order to maximize profit.
The player cannot build on the territory of cities and industrial facilities; however, stops and roads can be connected along their edges. The tiles comprising the cities consist of buildings and roads. The player cannot modify the internal road network of the cities, but vehicles can use them for transportation.



## Requirements

- Java 21

## Running

```bash
./gradlew desktop:run
```

# For Contributors

## Building

Portable ZIP package:

```bash
./gradlew desktop:packagePortableZip
```

Output: `desktop/build/distributions` and `desktop/build/packaging/output`

## Testing

```bash
./gradlew test
```

With coverage report:

```bash
./gradlew test jacocoTestReport
```

Report output: `core/build/reports/jacoco/test/html/index.html`