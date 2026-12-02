package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamGuardRepository;
import com.supptic.spamguard.model.Analyse;

import java.util.List;

public final class AnalyseViewModel extends ViewModel {
    private final SpamGuardRepository repository = SpamGuardRepository.getInstance();

    public LiveData<List<Analyse>> getHistorique() {
        return repository.getHistory();
    }

    public void viderHistorique() {
        repository.clearHistory();
    }
}
