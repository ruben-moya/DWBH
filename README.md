# OECD Wellness Hub

## Local docker setup (will initialzied DB with data points)
```
docker compose up -d
```

## Local developmetn setup
Install JDK 21 and Maven 3.9.9
```
mvn clean install
```
Set up MongoDB for developmetn

Run with local profile (Use VSCode launch.json to run Spring Boot App with local profile) or
```
java -Dspring.profiles.active=local -jar target\wellnesshub-*.jar
```

## Copy, translation, and data

Website copy, translation tokens, survey questions, and country-name reference spreadsheets are provided by the project team outside this repo.

## MongoDB

Configure connection via environment variables or your deployment’s secrets manager. Do not commit credentials or connection strings.

Typical settings:

- Database name: `wellness_hub` (or as configured for your environment)
- Prefer a `mongodb+srv://` URI when your cluster exposes a DNS SRV record
- Enable TLS (`ssl=true` or equivalent) when required by your provider

Use separate credentials per environment (development, staging, production) and least-privilege users (e.g. read-only where appropriate).

## Container base images (OpenJDK 21)

- [UBI 8 OpenJDK 21 (builder)](https://catalog.redhat.com/software/containers/ubi8/openjdk-21/653fb7e21b2ec10f7dfc10d0?architecture=amd64&image=6639f702a4607436162949fd&container-tabs=gti)
- [UBI 8 OpenJDK 21 runtime](https://catalog.redhat.com/software/containers/ubi8/openjdk-21-runtime/653fd184292263c0a2f14d69?architecture=amd64&image=6639f602a460743616294610&container-tabs=gti)

## Embedding (iframe)

Replace the `src` with your deployed hub URL (staging or production).

```html
<iframe src="https://your-wellness-hub.example" width="100%" height="1100"></iframe>
<script>
    (function () {
        const iframe = document.querySelector('iframe#digital-well-being-hub');
        if (!iframe) {
            return;
        }

        window.addEventListener("scroll", sendMessageToIframe);
        window.addEventListener("resize", sendMessageToIframe);
        window.addEventListener("message", handleMessageFromIframe);

        function handleMessageFromIframe(event) {
            if (!iframe.src.startsWith(event.origin)) {
                return;
            }
            const data = event.data;
            if (!data) {
                return;
            }
            if (data.type === "setHeight") {
                iframe.setAttribute("height", `${data.height}px`)
            } else if (data.type === "scrollTo") {
                window.scrollTo({
                    top: data.y + iframe.getBoundingClientRect().top + window.scrollY,
                    behavior: "smooth"
                });
            }
        }

        function sendMessageToIframe() {
            const boundingClientRect = iframe.getBoundingClientRect();
            iframe.contentWindow.postMessage({
                type: "iframePosition",
                iframeClientTop: boundingClientRect.top,
                windowInnerHeight: window.innerHeight,
                windowScrollY: window.scrollY
            }, "*");
        }
    })();
</script>
```

## Digital Well-being Explorer

## Kendo custom build

### Web

* MultiSelect
    * Mobile scroller
* DropdownList
    * MobileScroller
* Validator

### DataViz

* Chart

### For reference here are generated CDN links

```html

<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.core.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.fx.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.userevents.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.draganddrop.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.mobile.scroller.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.data.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.popup.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.floatinglabel.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.label.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.html.base.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.html.icon.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.icons.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.html.button.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.actionsheet.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.list.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.dropdownlist.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.html.chip.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.html.chiplist.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.multiselect.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.color.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.drawing.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.dataviz.core.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.dataviz.themes.min.js"></script>
<script src="https://kendo.cdn.telerik.com/2024.3.806/js/kendo.dataviz.chart.min.js"></script>


```

## JS module versions

* RxJS 7.8.1 https://rxjs.dev/guide/installation
* jQuery 3.7.1 https://jquery.com/download/
* KenduUI
  2024.3.806 https://www.telerik.com/download/custom-download?_gl=1*z5pzfk*_gcl_au*NTE3Nzg4NDAzLjE3MjQ2MDU0Njk.*_ga*MjE0MDUzMjA1NC4xNzE2ODA0MTIz*_ga_9JSNBCSF54*MTcyNTI2MzMyOS4xNy4xLjE3MjUyNzY3MzkuNDkuMC4w

## Hazelcast (Spring)

https://docs.hazelcast.com/hazelcast/5.5/spring/configuration

## Docker

```text
docker build -t oecd-wellness-hub:<version> --no-cache .
```

Tag and push to your organization’s container registry as required by CI/CD.

## Observability

Log and metrics dashboards depend on your hosting environment. Configure searches and dashboards for your cluster namespace and application name in Splunk, Metabase, or equivalent tools.

## Queries

### Query to get sessions of surveys in progress
```javascript
db = db.getSiblingDB("wellness_hub");
db.getCollection("sessions").aggregate(
    [
        {
            "$match" : {
                "expireAt" : {
                    "$gt" : ISODate("2024-11-26T12:00:39.927+0000")
                }
            }
        }, 
        {
            "$project" : {
                "session" : "$$ROOT",
                "sessionSize" : {
                    "$binarySize" : "$attr"
                }
            }
        }, 
        {
            "$match" : {
                "sessionSize" : {
                    "$gt" : NumberInt(1000)
                }
            }
        }, 
        {
            "$sort" : {
                "sessionSize" : NumberInt(-1)
            }
        }
    ], 
    {
        "allowDiskUse" : false
    }
);


```
