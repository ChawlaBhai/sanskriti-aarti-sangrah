const fs = require('fs');
const PDFParse = require('pdf-parse').PDFParse;

let dataBuffer = fs.readFileSync('./Aarti_Sangrah_Complete.pdf');

PDFParse(dataBuffer).then(function(data) {
    fs.writeFileSync('/tmp/pdf_extract.txt', data.text);
    console.log("PDF parsed and written to /tmp/pdf_extract.txt. Total characters: " + data.text.length);
}).catch(err => {
    console.error(err);
});
