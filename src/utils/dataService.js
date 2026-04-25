let cachedData = null;
let fetchPromise = null;

export const fetchData = async () => {
  if (cachedData) return cachedData;
  if (fetchPromise) return fetchPromise;

  fetchPromise = fetch('data/aarti_data.json')
    .then(res => res.json())
    .then(data => {
      cachedData = data;
      fetchPromise = null;
      return data;
    });

  return fetchPromise;
};

export const getData = () => cachedData;

// Helper to get all content flattened
export const getAllContent = (data) => {
  if (!data) return [];
  return [...(data.aartis || []), ...(data.bhajans || []), ...(data.shlokas || [])];
};
