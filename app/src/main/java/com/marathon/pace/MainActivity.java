package com.marathon.pace;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import com.marathon.pace.data.AppStore;
import com.marathon.pace.ui.CalcSection;
import com.marathon.pace.ui.HistorySection;
import com.marathon.pace.ui.PlanSection;
import com.marathon.pace.ui.SectionHost;
import com.marathon.pace.ui.UiUtils;

public class MainActivity extends Activity implements SectionHost {

    private AppStore store;
    private PlanSection planSection;
    private CalcSection calcSection;
    private HistorySection historySection;

    private View planView;
    private View calcView;
    private View historyView;

    private View[] tabItems;
    private TextView[] tabTexts;
    private View[] tabIndicators;

    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        store = new AppStore(this);

        TextView versionLabel = findViewById(R.id.version_label);
        versionLabel.setText("v" + UiUtils.versionName(this));

        planView = findViewById(R.id.plan_view);
        calcView = findViewById(R.id.calc_view);
        historyView = findViewById(R.id.history_view);

        tabItems = new View[]{
                findViewById(R.id.tab_plan_item),
                findViewById(R.id.tab_calc_item),
                findViewById(R.id.tab_history_item)
        };
        tabTexts = new TextView[]{
                findViewById(R.id.tab_plan_text),
                findViewById(R.id.tab_calc_text),
                findViewById(R.id.tab_history_text)
        };
        tabIndicators = new View[]{
                findViewById(R.id.tab_plan_indicator),
                findViewById(R.id.tab_calc_indicator),
                findViewById(R.id.tab_history_indicator)
        };

        planSection = new PlanSection(this, planView, store, this);
        calcSection = new CalcSection(this, calcView, store, this);
        historySection = new HistorySection(this, historyView, store, this);

        for (int i = 0; i < tabItems.length; i++) {
            final int index = i;
            tabItems[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectTab(index);
                }
            });
        }

        historySection.refresh();
        selectTab(0);
    }

    private void selectTab(int index) {
        currentTab = index;
        planView.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        calcView.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        historyView.setVisibility(index == 2 ? View.VISIBLE : View.GONE);

        for (int i = 0; i < tabItems.length; i++) {
            boolean selected = i == index;
            tabItems[i].setSelected(selected);
            tabTexts[i].setSelected(selected);
            tabIndicators[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }

        if (index == 2) {
            historySection.refresh();
        }
        UiUtils.hideKeyboard(this);
    }

    @Override
    public void onHistoryChanged() {
        historySection.refresh();
    }

    @Override
    public void onDataCleared() {
        planSection.resetAll();
        calcSection.resetAll();
        historySection.refresh();
        selectTab(0);
        Toast.makeText(this, R.string.history_clear_done, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (planSection != null) {
            planSection.saveNow();
        }
    }

    @Override
    public void onBackPressed() {
        if (currentTab != 0) {
            selectTab(0);
            return;
        }
        super.onBackPressed();
    }
}
