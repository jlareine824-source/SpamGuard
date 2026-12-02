package com.supptic.spamguard.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.supptic.spamguard.R;
import com.supptic.spamguard.model.Analyse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AnalyseAdapter extends ListAdapter<Analyse, AnalyseAdapter.AnalyseViewHolder> {
    private static final SimpleDateFormat HEURE =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    public AnalyseAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analyse, parent, false);
        return new AnalyseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class AnalyseViewHolder extends RecyclerView.ViewHolder {
        private final ImageView icone;
        private final TextView texte;
        private final TextView verdict;
        private final TextView heure;
        private final TextView pourcentage;

        AnalyseViewHolder(@NonNull View itemView) {
            super(itemView);
            icone = itemView.findViewById(R.id.ivIcone);
            texte = itemView.findViewById(R.id.tvTexte);
            verdict = itemView.findViewById(R.id.tvVerdict);
            heure = itemView.findViewById(R.id.tvHeure);
            pourcentage = itemView.findViewById(R.id.tvPourcentage);
        }

        void bind(Analyse analyse) {
            boolean spam = analyse.getReponse().isSpam();
            int color = ContextCompat.getColor(
                    itemView.getContext(), spam ? R.color.history_danger : R.color.history_safe);
            int background = ContextCompat.getColor(
                    itemView.getContext(),
                    spam ? R.color.history_danger_container : R.color.history_safe_container);

            icone.setImageResource(
                    spam ? R.drawable.ic_history_danger : R.drawable.ic_history_check);
            icone.setBackgroundTintList(ColorStateList.valueOf(background));
            ImageViewCompat.setImageTintList(icone, ColorStateList.valueOf(color));

            texte.setText(analyse.getTexte());
            verdict.setText(
                    spam ? R.string.historique_verdict_spam : R.string.historique_verdict_fiable);
            verdict.setTextColor(color);
            heure.setText(itemView.getContext().getString(
                    R.string.historique_heure_format,
                    HEURE.format(new Date(analyse.getHorodatage()))));
            pourcentage.setText(itemView.getContext().getString(
                    R.string.historique_pourcentage_format,
                    analyse.getReponse().getConfiance()));
            pourcentage.setTextColor(color);
        }
    }

    private static final DiffUtil.ItemCallback<Analyse> DIFF =
            new DiffUtil.ItemCallback<Analyse>() {
                @Override
                public boolean areItemsTheSame(@NonNull Analyse first, @NonNull Analyse second) {
                    return first.getHorodatage() == second.getHorodatage();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Analyse first, @NonNull Analyse second) {
                    return first.getTexte().equals(second.getTexte())
                            && first.getReponse().isSpam() == second.getReponse().isSpam()
                            && first.getReponse().getProbabiliteSpam()
                            == second.getReponse().getProbabiliteSpam();
                }
            };
}
