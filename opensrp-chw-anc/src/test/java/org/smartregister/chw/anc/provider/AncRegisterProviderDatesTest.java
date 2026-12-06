package org.smartregister.chw.anc.provider;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import android.app.Application;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import org.joda.time.DateTimeUtils;
import org.joda.time.LocalDate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.smartregister.chw.anc.util.DBConstants;
import org.smartregister.chw.opensrp_chw_anc.R;
import org.smartregister.commonregistry.CommonPersonObjectClient;

import java.text.MessageFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(application = Application.class, sdk = 28)
public class AncRegisterProviderDatesTest {
    private Context context;
    private AncRegisterProvider provider;
    private AncRegisterProvider.RegisterViewHolder row;

    @Before
    public void setUp() {
        DateTimeUtils.setCurrentMillisFixed(new LocalDate(2026, 1, 12).toDateTimeAtStartOfDay().getMillis());
        context = RuntimeEnvironment.application;
        provider = new AncRegisterProvider(context, null, Collections.emptySet(), null, null);
        row = provider.new RegisterViewHolder(new View(context));
        row.patientName = new TextView(context);
        row.patientAge = new TextView(context);
        row.villageTown = new TextView(context);
        row.dueButton = new Button(context);
        row.patientColumn = new View(context);
        row.registerColumns = new View(context);
        row.dueWrapper = new View(context);
    }

    @After
    public void tearDown() {
        DateTimeUtils.setCurrentMillisSystem();
    }

    @Test
    public void malformedMenstrualDateKeepsKnownAgeAndBindsPatient() {
        CommonPersonObjectClient patient = patient("2000-01-01", "31-02-2025");

        provider.getView(null, patient, row);

        assertEquals(ageText(), row.patientAge.getText().toString());
        assertSame(patient, row.patientColumn.getTag());
    }

    @Test
    public void validMenstrualDateStillShowsGestationalWeeks() {
        provider.getView(null, patient("2000-01-01", "01-12-2025"), row);

        assertEquals(MessageFormat.format("{0}, {1}: {2} {3}", ageText(),
                context.getString(R.string.gestation_age_initial), "6", context.getString(R.string.weeks)),
                row.patientAge.getText().toString());
    }

    @Test
    public void missingDatesDoNotLeaveThePreviousPatientsAgeOrGestation() {
        provider.getView(null, patient("2000-01-01", "01-12-2025"), row);
        provider.getView(null, patient("2000-01-01", ""), row);
        assertEquals(ageText(), row.patientAge.getText().toString());

        provider.getView(null, patient("", ""), row);
        assertEquals("", row.patientAge.getText().toString());

        provider.getView(null, patient("unknown", ""), row);
        assertEquals("", row.patientAge.getText().toString());
    }

    private CommonPersonObjectClient patient(String dateOfBirth, String lastMenstrualPeriod) {
        Map<String, String> columns = new HashMap<>();
        columns.put(DBConstants.KEY.DOB, dateOfBirth);
        columns.put(DBConstants.KEY.LAST_MENSTRUAL_PERIOD, lastMenstrualPeriod);
        CommonPersonObjectClient patient = new CommonPersonObjectClient("test-patient", columns, "Test patient");
        patient.setColumnmaps(columns);
        return patient;
    }

    private String ageText() {
        return MessageFormat.format("{0}: {1}", context.getString(R.string.age), 26);
    }
}
