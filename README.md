# Elevatorproject

# Modules 
## Classes
**Central controller**: receives passengers' requests and chooses the best elevator
- Main: starts the server on port 8000.
- CentralServer: receives the HTTP messages and sends the answers.
- Json: converts to and from JSON.
- CentralService: checks the requests and chooses an elevator.
- NearestDispatcher: finds the nearest elevator that is not full.
- ElevatorRegistry: keeps the status of each elevator and whether it is alive.
- ElevatorClient: sends the command to the elevator.
- Config: number of elevators and floors.
- TripRequest: a passenger's request.
- ElevatorStatus: the status of an elevator.
- ElevatorState: the states of an elevator.
- Direction: the directions of an elevator.

**User interface**: lets passengers ask for an elevator


**Evaluation system**: tests and scenarios for elevators


**Elevator controller**: controls each elevator 
