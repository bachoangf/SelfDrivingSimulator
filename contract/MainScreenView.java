package contract;

public interface MainScreenView {
    public void setPresenter(MainScreenPresenter presenter); 
    public void modelChanges();
    public void shutdown();
}
