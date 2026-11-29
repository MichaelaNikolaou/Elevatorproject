package gr.aueb.elevators.central.service;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.dispatch.NearestDispatcher;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.model.ElevatorStatus;
import gr.aueb.elevators.central.model.TripRequest;
import gr.aueb.elevators.central.registry.ElevatorRegistry;

//it validates passenger requests
//choice of the best elevator and send its command
//it receives each elevator status
//manages configurations from class Config

public class CentralService {
    
    private ElevatorRegistry registry;
    private Config config;
    private NearestDispatcher dispatcher;  
    private ElevatorClient client;    
    private int nextRequestID = 1; //first request from client no1

    //constructor 
    public CentralService(ElevatorRegistry registry, Config config, ElevatorClient client) {
        this.registry = registry;
        this.config = config;
        this.client = client;
        this.dispatcher = new NearestDispatcher();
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

    //chooses the nearest elevator and
    //if it does not answers ok it tries the next elevator
    public String assignElevator(TripRequest request, int requestId) {

        //only the elevators that are alive
        ElevatorStatus[] candidates = registry.getAlive();

        while (true) {
            ElevatorStatus nearest = dispatcher.choose(request, candidates);

            //no elevator left
            if (nearest == null) {
                throw new IllegalStateException("No elevator is available");
            }

            //send the command; true means the elevator answered "OK"
            boolean accepted = client.send(nearest, requestId, request.from(), request.to());

            if (accepted) {
                return nearest.getId();
            }

            //it did not accept: remove it and try the next one
            candidates = without(candidates, nearest);
        }
    }

    //returns a new table with all the elevators except the one we give
    private ElevatorStatus[] without(ElevatorStatus[] elevators, ElevatorStatus removed) {
        ElevatorStatus[] result = new ElevatorStatus[elevators.length - 1];
        int next = 0;

        for (int i = 0; i < elevators.length; i++) {
            if (elevators[i] != removed) {
                result[next] = elevators[i];
                next = next + 1;
            }
        }
        return result;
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
