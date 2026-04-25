const fs = require('fs');
const path = './src/data/aarti_data.json';
const data = JSON.parse(fs.readFileSync(path, 'utf8'));

// Find the deity
const brahma = data.deities.find(d => d.id === 'deity_brahma');
if (brahma) {
  brahma.name_english = 'Bramha';
}

fs.writeFileSync(path, JSON.stringify(data, null, 2));
console.log('Updated Brahma to Bramha');
