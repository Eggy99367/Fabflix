#!/bin/bash
cd frontend

npm run build

rm -rf ../WebContent/static
rm -f ../WebContent/index.html
rm -f ../WebContent/asset-manifest.json
rm -f ../WebContent/favicon.ico
rm -f ../WebContent/logo192.png
rm -f ../WebContent/logo512.png
rm -f ../WebContent/manifest.json
rm -f ../WebContent/robots.txt

cp -r build/* ../WebContent/