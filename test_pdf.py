import sys
try:
    import PyPDF2
    with open('/Users/sadhu/Web+AI/Websites/sanskriti-aarti-sangrah/Aarti_Sangrah_Complete.pdf', 'rb') as file:
        reader = PyPDF2.PdfReader(file)
        text = ''
        for page in reader.pages[:2]: # just read first 2 pages to test
            text += page.extract_text()
        print("Success, length:", len(text))
        print(text[:200])
except Exception as e:
    print("Failed:", e)
