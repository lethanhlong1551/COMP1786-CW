using MAUIEventManager.Models;
using MAUIEventManager.Services;
using static Microsoft.IO.RecyclableMemoryStream;
using FirebaseService = MAUIEventManager.Services.FirebaseService;

namespace MAUIEventManager;

public partial class MainPage : ContentPage
{
    private readonly FirebaseService _firebaseService = new();
    private List<Event> _allEvents = new();
    private bool _showFavouritesOnly = false;

    public MainPage()
    {
        InitializeComponent();
        LoadEventsAsync();
    }

    private async void LoadEventsAsync()
    {
        _allEvents = await _firebaseService.GetEventsFromCloudAsync();

        // Tải danh sách ID đã lưu yêu thích từ Preferences (Câu h)
        string favIdsStr = Preferences.Get("FavouriteEventIds", "");
        var favIds = favIdsStr.Split(',', StringSplitOptions.RemoveEmptyEntries).ToList();

        foreach (var ev in _allEvents)
        {
            ev.IsFavourite = favIds.Contains(ev.Id.ToString());
        }

        ApplyFilter();
    }

    private void ApplyFilter()
    {
        string query = sbSearch.Text?.Trim().ToLower() ?? "";

        var filtered = _allEvents.Where(e =>
            (string.IsNullOrEmpty(query) || e.Name.ToLower().Contains(query) || e.Date.Contains(query)) &&
            (!_showFavouritesOnly || e.IsFavourite)
        ).ToList();

        cvEvents.ItemsSource = filtered;
    }

    private void OnSearchTextChanged(object sender, TextChangedEventArgs e)
    {
        ApplyFilter();
    }

    private void OnShowAllClicked(object sender, EventArgs e)
    {
        _showFavouritesOnly = false;
        ApplyFilter();
    }

    private void OnShowFavouritesClicked(object sender, EventArgs e)
    {
        _showFavouritesOnly = true;
        ApplyFilter();
    }

    private void OnRefreshClicked(object sender, EventArgs e)
    {
        LoadEventsAsync();
    }

    private void OnFavouriteToggled(object sender, EventArgs e)
    {
        if (sender is Button btn && btn.BindingContext is Event selectedEvent)
        {
            selectedEvent.IsFavourite = !selectedEvent.IsFavourite;

            // Cập nhật lại chuỗi ID Favourite trong Preferences
            var favIds = _allEvents.Where(ev => ev.IsFavourite).Select(ev => ev.Id.ToString()).ToList();
            Preferences.Set("FavouriteEventIds", string.Join(",", favIds));

            ApplyFilter();
        }
    }
}