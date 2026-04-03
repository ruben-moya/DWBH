# Queries

## access_mobile_broadband_coverage
Individuals using the Internet by income class (Share for low-income total and ratio between bottom/top for breakdown)

### Total
```javascript
db.getCollection("data").aggregate(

    // Pipeline
    [
        // Stage 1
        {
            $sort: {
                "LOCATION": 1,
                "obsTime": -1
            }
        },

        // Stage 2
        {
            $match: { WBD : "WBD_01", IID : "WBD_01_3", AGE : "Y16T74", EDUC : "TOTAL", INCOME : "IND_TOTAL", SEX : "TOTAL", EMP : "TOTAL" }
        },

        // Stage 3
        {
            $group: {
                _id: "$LOCATION",
                mostRecentDocument: { $first: "$$ROOT" }
            }
        },

        // Stage 4
        {
            $replaceRoot: {
                newRoot: "$mostRecentDocument"
            }
        }
    ]

);
```

### Income quantile - Ratio (Bottom/Top)
```javascript
db.getCollection("data").aggregate(

    // Pipeline
    [
        // Stage 1
        {
            $sort: {
                "LOCATION": 1,
                "obsTime": -1
            }
        },

        // Stage 2
        {
            $match: { WBD : "WBD_01", IID : "WBD_01_3", AGE : "TOTAL", EDUC : "TOTAL", SEX : "TOTAL", EMP : "TOTAL", SERIES: "RATIO_IND_QNT1_QNT5" }
        },

        // Stage 3
        {
            $group: {
                _id: "$LOCATION",
                mostRecentDocument: { $first: "$$ROOT" }
            }
        },

        // Stage 4
        {
            $replaceRoot: {
                newRoot: "$mostRecentDocument"
            }
        }
    ]
);
```