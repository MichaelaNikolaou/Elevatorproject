package gr.aueb.elevators.central.service;

import gr.aueb.elevators.central.model.Config;

import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.registry.ElevatorRegistry;

//it validates passenger requests
//choice of the best elevator
//it receives each elevator status
//manages configurations from class Config

public class CentralService {
    
    private ElevatorRegistry registry;
    private Config config;
    private int nextRequestID = 1; //first request from client no1

    //constructor 
    public CentralService(ElevatorRegistry registry, Config config) {
        this.registry = registry;
        this.config = config;
    }

    //checks client's request and returns number of requestId
    public int submitRequest(TripRequest request) {

        if(request == null) {
            throw new IllegalArgumentException("Request is missing");
        }

        int from = request.from();
        int to = request.to();
        int floors = config.floors();

        //exceptions 
        if (from >= floors || to >= floors) {
            throw new IllegalArgumentException("Floor does not exist in this building");
        }

        int requestId = nextRequestID;
        nextRequestID = nextRequestID +1;
        return requestId;
    }

    public String chooseElevator(TripRequest request) {

        int from = request.from();
        
        ElevatorStatus[] elevators = registry.getAll();
        String nearest = null;  //letter of the nearest elevator
        
        int bestDistance = 400; //random int >maxFloors

        for (int i = 0; i < elevators.length; i++) {
            
            ElevatorStatus e = elevators[i];

            if (e == null) {
             continue;
            }
        
            //check if the elevator works and has free space
            boolean works = registry.isAlive(e.getId());
            boolean hasSpace = e.getLoad() < e.getCapacity();

            if(works && hasSpace) {
             int distance = Math.abs(e.getFloor() - from);

               if(distance < bestDistance) {
                bestDistance = distance;
                nearest = e.getId();
                }
            }
        }

        if(nearest == null) {
            throw new IllegalStateException("No elevator is available");
        }

        return nearest;
    }
    
    //saves the state of an elevator 
    public void reportStatus(ElevatorStatus status) {

        if (status == null) {
            throw new IllegalArgumentException("Status is missing");
        }

        String id = status.getId();

        if (id == null || id.length() != 1) {
            throw new IllegalArgumentException("Elevator id must be one letter");
        }

        char letter = id.charAt(0);

        if (letter < 'A' || letter > 'T') {
            throw new IllegalArgumentException("Elevator id must be a letter from A to T");
        }

        registry.update(status);
    }

    //return all the elevators in a table
    public ElevatorStatus[] getElevators() {
        return registry.getAll();
    }

    // tells if the elevator with this id sent a status recently
    public boolean isAlive(String id) {
        return registry.isAlive(id);
    }

    //returns new config
    public void setConfig(Config newConfig) {
        if (newConfig == null) {
            throw new IllegalArgumentException("Config is missing");
        }
        this.config = newConfig;
    }

    public Config getConfig() {
        return config;
    }
}
