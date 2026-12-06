package edu.course.minispring.tests.business;

import edu.course.demo.library.exception.NotificationException;
import edu.course.demo.library.legacy.LegacySmsClient;
import edu.course.demo.library.notice.SmsNoticeAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * T17/L07-L08: the adapter owns the impedance mismatch between the immutable third-party
 * SMS client and the {@code NoticeSender} boundary.
 *
 * <p>Mockito 5 uses the inline mock maker, so the final {@code LegacySmsClient} can be
 * mocked without adding another artifact or touching the class.</p>
 */
@ExtendWith(MockitoExtension.class)
class SmsNoticeAdapterTest {

    @Mock
    private LegacySmsClient client;

    @Test
    void t17_adapterCallsPushTextOnceWithRecipientAndMessage() {
        when(client.pushText("U001", "借阅成功:B001")).thenReturn(true);

        new SmsNoticeAdapter(client).send("U001", "借阅成功:B001");

        verify(client, times(1)).pushText("U001", "借阅成功:B001");
    }

    @Test
    void t17_falseBecomesNotificationException() {
        when(client.pushText(anyString(), anyString())).thenReturn(false);

        NotificationException failure = assertThrows(NotificationException.class,
                () -> new SmsNoticeAdapter(client).send("U001", "借阅成功:B001"));

        assertTrue(failure.getMessage().contains("U001"));
        verify(client, times(1)).pushText("U001", "借阅成功:B001");
    }

    @Test
    void t17_thirdPartyClassKeepsItsDeclarationAndSignature() throws NoSuchMethodException {
        assertTrue(Modifier.isFinal(LegacySmsClient.class.getModifiers()),
                "LegacySmsClient must stay final and unmodified");
        Method pushText = LegacySmsClient.class.getMethod("pushText", String.class, String.class);
        assertEquals(boolean.class, pushText.getReturnType());
        assertTrue(Modifier.isPublic(pushText.getModifiers()));
    }
}
