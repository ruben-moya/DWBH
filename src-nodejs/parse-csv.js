const csvFilePath = `${__dirname}/../project_assets/WISE-DWB-Consolidated-Dataset.csv`;
const csv = require("csvtojson");
const { MongoClient } = require('mongodb');

(async () => {
  const url = 'mongodb+srv://wellness_hub:db_password@mongodb.dev.com/wellness_hub?ssl=true';
  const client = new MongoClient(url);
  try {
    const jsonArray = await csv({ trim: true, ignoreEmpty: true }).fromFile(csvFilePath);
    console.log(jsonArray[0]);
    await client.connect();
    console.log('Connected successfully to server');
    const db = client.db("wellness_hub");
    const collection = db.collection('consolidated_data');
    await collection.insertMany(jsonArray);
    console.log('Data inserted successfully');
  } catch (error) {
    console.log(error);
    process.exit(1);
  } finally {
    await client.close();
    process.exit(0);
  }
})();
