import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pcbsys.nirvana.nAdminAPI.*;

import java.io.File;
import java.util.Optional;

public class UMAdminTool {

    static class Config {
        public String url;
        public String action;
        public String type;
        public String name;
        public String folder = "/";
        public String realmUrl;
        public String xmlFile;
        public boolean replace = false;
    }

    public static void main(String[] args) {
        String configPath = null;

        for (int i = 0; i < args.length; i++) {
            if ("--config".equals(args[i]) && i + 1 < args.length) {
                configPath = args[++i];
            }
        }

        Config config = configPath != null ? loadConfigFromFile(configPath) : loadConfigFromEnv();

        if (config.url == null || config.action == null || config.type == null) {
            System.err.println("Missing required configuration: url, action, type.");
            System.exit(1);
        }

        try {
            nRealmNode realm = new nRealmNode(config.url);
            nAdminSession session = realm.createSession();
            session.init();

            switch (config.action.toLowerCase()) {
                case "create":
                    handleCreate(realm, config);
                    break;
                case "delete":
                    handleDelete(realm, config);
                    break;
                case "import-realm":
                    handleImportRealm(realm, config);
                    break;
                default:
                    System.err.println("Unknown action: " + config.action);
            }

            session.close();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Config loadConfigFromFile(String path) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(new File(path));
            Config config = new Config();
            config.url = get(root, "url");
            config.action = get(root, "action");
            config.type = get(root, "type");
            config.name = get(root, "name");
            config.folder = Optional.ofNullable(get(root, "folder")).orElse("/");
            config.realmUrl = get(root, "realmUrl");
            config.xmlFile = get(root, "xmlFile");
            config.replace = root.has("replace") && root.get("replace").asBoolean(false);
            return config;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load config from file: " + e.getMessage(), e);
        }
    }

    private static Config loadConfigFromEnv() {
        Config config = new Config();
        config.url = System.getenv("UM_URL");
        config.action = System.getenv("UM_ACTION");
        config.type = System.getenv("UM_TYPE");
        config.name = System.getenv("UM_NAME");
        config.folder = Optional.ofNullable(System.getenv("UM_FOLDER")).orElse("/");
        config.realmUrl = System.getenv("UM_REALM_URL");
        config.xmlFile = System.getenv("UM_XML_FILE");
        config.replace = Optional.ofNullable(System.getenv("UM_REPLACE"))
                     .map(Boolean::parseBoolean).orElse(false);   
        return config;
    }

    private static String get(JsonNode root, String field) {
        return root.has(field) ? root.get(field).asText() : null;
    }

    private static void handleCreate(nRealmNode realm, Config cfg) throws Exception {
        switch (cfg.type.toLowerCase()) {
            case "channel":
                nChannelAttributes chanAttr = new nChannelAttributes(cfg.name);
                chanAttr.setChannelMode(nChannelAttributes.MODE_SIMPLE);
                realm.createChannel(cfg.folder, chanAttr);
                System.out.println("Channel created: " + cfg.folder + "/" + cfg.name);
                break;
            case "queue":
                nQueueAttributes queueAttr = new nQueueAttributes(cfg.name);
                realm.createQueue(cfg.folder, queueAttr);
                System.out.println("Queue created: " + cfg.folder + "/" + cfg.name);
                break;
            case "cluster":
                realm.createCluster();
                System.out.println("Cluster created on: " + realm.getName());
                break;
            case "realm":
                if (cfg.realmUrl == null) {
                    System.err.println("Missing realmUrl for adding realm to cluster.");
                    return;
                }
                realm.getCluster().addRealm(cfg.realmUrl);
                System.out.println("Realm added to cluster: " + cfg.realmUrl);
                break;
            default:
                System.err.println("Invalid type for create: " + cfg.type);
        }
    }

    private static void handleDelete(nRealmNode realm, Config cfg) throws Exception {
        switch (cfg.type.toLowerCase()) {
            case "channel":
                realm.deleteChannel(cfg.folder, cfg.name);
                System.out.println("Channel deleted: " + cfg.folder + "/" + cfg.name);
                break;
            case "queue":
                realm.deleteQueue(cfg.folder, cfg.name);
                System.out.println("Queue deleted: " + cfg.folder + "/" + cfg.name);
                break;
            case "cluster":
                nCluster cluster = realm.getCluster();
                cluster.removeAllRealms();
                realm.deleteCluster();
                System.out.println("Cluster deleted on: " + realm.getName());
                break;
            case "realm":
                if (cfg.realmUrl == null) {
                    System.err.println("Missing realmUrl for removing realm from cluster.");
                    return;
                }
                realm.getCluster().removeRealm(cfg.realmUrl);
                System.out.println("Realm removed from cluster: " + cfg.realmUrl);
                break;
            default:
                System.err.println("Invalid type for delete: " + cfg.type);
        }
    }

    private static void handleImportRealm(nRealmNode realm, Config cfg) {
        if (cfg.xmlFile == null) {
            System.err.println("Missing xmlFile for import-realm action.");
            return;
        }

        try (FileInputStream fis = new FileInputStream(cfg.xmlFile)) {
            realm.importRealmConfiguration(fis, cfg.replace);
            System.out.println("Realm XML import successful. File: " + cfg.xmlFile +
                (cfg.replace ? " [replaced existing configs]" : ""));
        } catch (Exception e) {
            System.err.println("Failed to import realm: " + e.getMessage());
            e.printStackTrace();
        }
    }
}