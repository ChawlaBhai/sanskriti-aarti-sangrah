import { registerPlugin } from '@capacitor/core';
import { Share } from '@capacitor/share';

/**
 * Directly requests the OS to pin a widget for the given content.
 */
export const addContentShortcut = async (content, language) => {
  const isHindi = language === 'hindi';
  const title = isHindi ? content.title_hindi : content.title_english;
  const deity = content.deity_name || 'Sanskriti';
  
  // Extract a high-quality preview of the text for the widget
  let contentPreview = '';
  try {
    const textTarget = isHindi 
      ? (content.text_hindi || content.lyrics_hindi || content.text_sanskrit)
      : (content.text_english || content.lyrics_english);

    if (textTarget) {
      if (Array.isArray(textTarget)) {
        contentPreview = textTarget[0];
      } else if (typeof textTarget === 'string') {
        // Grab the first line or first 60 characters and ensure it's not cut mid-word
        const firstLine = textTarget.split('\n')[0].trim();
        contentPreview = firstLine.length > 80 
          ? firstLine.substring(0, 77) + '...' 
          : firstLine;
      }
    }

    if (!contentPreview && content.meaning_summary) {
        contentPreview = content.meaning_summary;
    }
  } catch (e) {
    console.error('Preview extraction failed', e);
  }

  // Use the direct JavascriptInterface bridge
  if (window.SanskritiBridge && window.SanskritiBridge.pinWidget) {
    console.log('Calling native SanskritiBridge.pinWidget for:', title);
    window.SanskritiBridge.pinWidget(
      title,
      deity,
      contentPreview || (isHindi ? 'दिव्य भक्ति...' : 'Divine Devotion...'),
      content.id
    );
    return true;
  } else {
    console.error('SanskritiBridge not found. Are you on a native Android device?');
    throw new Error('Native bridge not available. Please rebuild with Android Studio.');
  }
};

export const initializeShortcutListener = () => {
    // Handled in App.jsx
};
