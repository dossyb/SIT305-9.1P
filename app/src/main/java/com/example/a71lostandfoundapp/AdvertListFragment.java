package com.example.a71lostandfoundapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class AdvertListFragment extends Fragment {

    private AdvertAdapter adapter;
    private TextView emptyView;
    private Spinner categoryFilterSpinner;

    public AdvertListFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_advert_list, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.advertRecyclerView);
        emptyView = view.findViewById(R.id.emptyStateTextView);
        categoryFilterSpinner = view.findViewById(R.id.categoryFilterSpinner);

        ArrayAdapter<CharSequence> filterAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.advert_filter_categories,
                android.R.layout.simple_spinner_item
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        if (categoryFilterSpinner != null) {
            categoryFilterSpinner.setAdapter(filterAdapter);
            categoryFilterSpinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    refreshList();
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    refreshList();
                }
            });
        }

        adapter = new AdvertAdapter(advert -> {
            Intent intent = new Intent(requireContext(), AdvertDetailActivity.class);
            intent.putExtra(AdvertDetailActivity.EXTRA_ADVERT_ID, advert.getId());
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        if (adapter == null) {
            return;
        }

        String selectedCategory = categoryFilterSpinner != null && categoryFilterSpinner.getSelectedItem() != null
                ? categoryFilterSpinner.getSelectedItem().toString()
                : getString(R.string.all_categories);

        java.util.List<Advert> adverts;
        if (getString(R.string.all_categories).equals(selectedCategory)) {
            adverts = AdvertRepository.getAllAdvertsReversed();
        } else {
            adverts = AdvertRepository.getAdvertsByCategory(selectedCategory);
        }

        adapter.submitList(adverts);
        if (emptyView != null) {
            emptyView.setVisibility(adverts.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }
}


