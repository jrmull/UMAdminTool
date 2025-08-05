# UMAdminTool

A command-line Java utility to administer **webMethods Universal Messaging** (UM) servers using the **nAdminAPI**.  
Supports creation and deletion of queues, channels, clusters, and realms, as well as importing realm configurations from XML.

---

## 🚀 Features

- ✅ Create/delete:
  - Channels
  - Queues
  - Clusters
  - Realm nodes in a cluster
- 📥 Import a realm configuration from an **Enterprise Manager-exported XML**
- 📄 Supports input via:
  - JSON config file
  - Environment variables

---

## 🧱 Prerequisites

- Java 8+
- [Maven](https://maven.apache.org/)
- Universal Messaging libraries:
  - Place `nAdminAPI.jar` from your UM installation into `lib/nAdminAPI.jar`

---

## 📦 Build the Project

```bash
# From project root
mvn clean package
```

This will generate:

target/um-admin-tool-1.0-SNAPSHOT.jar

## 📄 Usage

You can run the tool using either a JSON configuration file or environment variables.

## 🔧 CLI: Using JSON Config
Example config.json:

```
{
  "url": "nsp://localhost:9000",
  "action": "create",
  "type": "channel",
  "name": "testChannel",
  "folder": "/demo"
}
```

Run the tool:

```
java -jar target/um-admin-tool-1.0-SNAPSHOT.jar --config config.json
```

## 🌿 CLI: Using Environment Variables

```
export UM_URL=nsp://localhost:9000
export UM_ACTION=create
export UM_TYPE=queue
export UM_NAME=myQueue
export UM_FOLDER=/demo

java -jar target/um-admin-tool-1.0-SNAPSHOT.jar
```

## 🛠 Actions and Parameters
| Action         | Type      | Additional Required Params      |
| -------------- | --------- | ------------------------------- |
| `create`       | `channel` | `name`, `folder` (optional)     |
| `create`       | `queue`   | `name`, `folder` (optional)     |
| `create`       | `cluster` | *(none)*                        |
| `create`       | `realm`   | `realmUrl`                      |
| `delete`       | `channel` | `name`, `folder` (optional)     |
| `delete`       | `queue`   | `name`, `folder` (optional)     |
| `delete`       | `cluster` | *(none)*                        |
| `delete`       | `realm`   | `realmUrl`                      |
| `import-realm` | *(none)*  | `xmlFile`, `replace` (optional) |

## 📥 Import Realm from XML

```
{
  "url": "nsp://localhost:9000",
  "action": "import-realm",
  "xmlFile": "exportedRealm.xml",
  "replace": true
}
```

## 📁 Project Structure

```
um-admin-tool/
├── pom.xml
├── lib/
│   └── nAdminAPI.jar      # ← Required manually from UM installation
├── src/
│   └── main/java/com/example/umadmin/
│       └── UMAdminTool.java
├── config.json            # ← Your optional configuration file
└── README.md
```

## 📓 Notes

* Ensure the realm is reachable via nsp:// or nhp:// protocol.

* For cluster operations, only one realm needs to be targeted (it manages the cluster).

* The tool requires administrative access rights.

## 🧪 Example Operations

**Create a Cluster**

```
{
  "url": "nsp://host1:9000",
  "action": "create",
  "type": "cluster"
}
```

**Add Realm to Cluster**

```
{
  "url": "nsp://host1:9000",
  "action": "create",
  "type": "realm",
  "realmUrl": "nsp://host2:9000"
}
```

**Import from XML**

```
{
  "url": "nsp://localhost:9000",
  "action": "import-realm",
  "xmlFile": "backup.realm",
  "replace": true
}
```
