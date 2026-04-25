// Google Apps Script Web App URL
// IMPORTANT: Replace this with the URL you get after deploying your Google Apps Script
const GOOGLE_SCRIPT_URL = 'https://script.google.com/macros/s/AKfycby1pf6uDxAkV0-qWIl1xPxtUwamGHnt8ki-QIySw-g9Xta8OaEdRlFjkIKoNSZgHPDP/exec';

/**
 * Adds a phone number to the offline sync queue
 * @param {string} phone - The phone number entered by the user
 */
export function queuePhoneNumberSync(phone) {
  if (!phone) return;

  try {
    const queue = JSON.parse(localStorage.getItem('sanskriti_sync_queue') || '[]');
    // Prevent duplicates
    if (!queue.includes(phone)) {
      queue.push(phone);
      localStorage.setItem('sanskriti_sync_queue', JSON.stringify(queue));
    }

    // Attempt sync immediately
    attemptSync();
  } catch (error) {
    console.error('Failed to queue phone number', error);
  }
}

/**
 * Attempts to sync queued phone numbers to the Google Sheet
 * Handles both online and offline states automatically
 */
export async function attemptSync() {
  if (!navigator.onLine || GOOGLE_SCRIPT_URL === 'YOUR_GOOGLE_SCRIPT_WEB_APP_URL_HERE') {
    return; // Wait until online or script URL is setup
  }

  try {
    const queue = JSON.parse(localStorage.getItem('sanskriti_sync_queue') || '[]');
    if (queue.length === 0) return;

    // We process the first item in the queue
    const phone = queue[0];

    // Create a form data object (easiest for Apps Script to parse)
    const formData = new FormData();
    formData.append('phone', phone);
    formData.append('timestamp', new Date().toISOString());

    const response = await fetch(GOOGLE_SCRIPT_URL, {
      method: 'POST',
      body: formData,
      mode: 'no-cors' // Fixes CORS issues with Google Scripts
    });

    // If we reach here, the network request was sent (no-cors makes status opaque, but threw no error)
    // Remove the synced item and save back
    queue.shift();
    localStorage.setItem('sanskriti_sync_queue', JSON.stringify(queue));

    // If there are more items, sync them too
    if (queue.length > 0) {
      setTimeout(attemptSync, 1000);
    }

  } catch (error) {
    console.error('Background sync failed, will retry later.', error);
  }
}

// Set up a listener so that when the phone comes back online, we try to sync
if (typeof window !== 'undefined') {
  window.addEventListener('online', attemptSync);

  // also try hitting it on app load
  setTimeout(attemptSync, 3000);
}
