const fs = require('fs');
const PDFParser = require('pdf2json');

let pdfParser = new PDFParser(this, 1);

pdfParser.on("pdfParser_dataError", errData => console.error(errData.parserError));
pdfParser.on("pdfParser_dataReady", pdfData => {
    fs.writeFileSync("/tmp/pdf_extract.txt", pdfParser.getRawTextContent());
    console.log("PDF parsed and written to /tmp/pdf_extract.txt");
});

pdfParser.loadPDF("./Aarti_Sangrah_Complete.pdf");
