'use strict';
const http = require('http');
const fs = require('fs');
const path = require('path');
const root = __dirname;
http.createServer((request, response) => {
  const file = path.join(root, decodeURIComponent(request.url.split('?')[0]));
  if (path.dirname(file) !== root) { response.writeHead(403); response.end(); return; }
  fs.readFile(file, (error, bytes) => {
    if (error) { response.writeHead(404); response.end(); return; }
    response.setHeader('Content-Type', file.endsWith('.js') ? 'application/javascript; charset=utf-8' : 'text/html; charset=utf-8');
    response.end(bytes);
  });
}).listen(61739, '127.0.0.1', () => console.log('http://127.0.0.1:61739/CourseImportExtractionTest.html'));
