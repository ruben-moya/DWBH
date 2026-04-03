import {watch} from "chokidar";
import {resolve} from "path";
import {copyFileSync} from "fs";


const staticAssetsPath = resolve("src/main/resources");
const targetPath = resolve("target/classes");

console.log(`Watching ${staticAssetsPath}`);

const watcher = watch(staticAssetsPath);
watcher
    .on("change", onFileChange)
    .on("add", onFileChange)
    .on('ready', () => console.log('Initial scan complete. Ready for changes'))
    .on('error', error => console.log(`Watcher error: ${error}`));


function onFileChange(path) {
    console.log(`File ${path} has been changed`);
    const relativePath = path.replace(staticAssetsPath, "");
    console.log(`Relative path: ${relativePath}`);
    const targetFilePath = `${targetPath}${relativePath}`;
    console.log(`Copying to ${targetFilePath}`);
    copyFileSync(path, targetFilePath);

}

