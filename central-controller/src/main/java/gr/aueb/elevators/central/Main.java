package gr.aueb.elevators.central;

import gr.aueb.elevators.central.client.ElevatorClient;
import gr.aueb.elevators.central.http.CentralServer;
import gr.aueb.elevators.central.model.Config;
import gr.aueb.elevators.central.registry.ElevatorRegistry;
import gr.aueb.elevators.central.service.CentralService;


public class Main {
    public static void main(String[] args) throws Exception {

        //apothikeusi katastasis kathe anelkistira
        ElevatorRegistry registry = new ElevatorRegistry();
        //arxikes rithmiseis kathe anelkistira
        Config config = Config.defaults();
        //stelnei tis entoles stous anelkistires
        ElevatorClient client = new ElevatorClient();

        //elegxei ta aitimata kai dialegei anelkistira
        CentralService service = new CentralService(registry, config, client);

        //server pou dexetai ta minimata
        CentralServer server = new CentralServer(service);
        int port = 8000;
        server.start(port);
        
    }
}
