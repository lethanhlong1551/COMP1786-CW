using System.Net.Http.Json;
using MAUIEventManager.Models;


namespace MAUIEventManager.Models;

public class FirebaseService
{
    private readonly HttpClient _httpClient;
    private const string FIREBASE_URL = "https://comp1786-cw-default-rtdb.asia-southeast1.firebasedatabase.app/events.json";

    public FirebaseService()
    {
        _httpClient = new HttpClient();
    }

    public async Task<List<Event>> GetEventsFromCloudAsync()
    {
        try
        {
            var events = await _httpClient.GetFromJsonAsync<List<Event>>(FIREBASE_URL);
            return events ?? new List<Event>();
        }
        catch (Exception ex)
        {
            System.Diagnostics.Debug.WriteLine($"Error fetching from Firebase: {ex.Message}");
            return new List<Event>();
        }
    }
}