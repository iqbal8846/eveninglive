package com.app.eveninglive.viewModel;

import androidx.databinding.ObservableBoolean;
import androidx.lifecycle.ViewModel;

public class ProfileViewModel extends ViewModel {
    public ObservableBoolean isLoading = new ObservableBoolean(true);
}
