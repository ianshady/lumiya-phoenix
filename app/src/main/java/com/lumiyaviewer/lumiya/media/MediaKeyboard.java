package com.lumiyaviewer.lumiya.media;

import android.view.KeyEvent;
import android.view.View;

/**
 * BUILD 9.1-diag (floating media keyboard): the pure
 * key-mapping and dispatch core of the in-app keyboard the
 * media controls overlay opens over a focused surface.
 *
 * Why not the system IME: on device (9.0-diag, log _0) the
 * surface WebView reports view focus on every tap
 * ("MEDIA clicktap ... focus=y") yet no soft keyboard ever
 * appears for a page text field. The WebView is created
 * with the APPLICATION context and lives in the activity's
 * holder translated fully off-screen at alpha 0.03 (the
 * 8.3/8.6 capture contract) -- an arrangement whose input
 * connection the IME does not honour. View focus is proven
 * NOT to be the missing piece, so this build stops relying
 * on the IME entirely: the panel's keys are dispatched as
 * KeyEvents, the hardware-keyboard path. With a text field
 * focused in the page, Blink consumes ACTION_DOWN/UP key
 * events and commits the characters itself -- no IME
 * session, no window-token negotiation, only the view
 * focus the tap staging already proves. With no field
 * focused the events fall through to the WebView's default
 * key handling, which is harmless.
 *
 * This class is deliberately free of UI: the panel layout
 * data (rows for the letter and symbol layers) lives here
 * so the rig grades exactly the key set the panel shows,
 * and buildKeyEvents/dispatchToView are the graded seam
 * the surface implementation calls.
 */
public final class MediaKeyboard {

    private MediaKeyboard() {
    }

    // Action codes for non-character keys.
    public static final int ACTION_NONE = 0;
    public static final int ACTION_SHIFT = 1;
    public static final int ACTION_BACKSPACE = 2;
    public static final int ACTION_ENTER = 3;
    public static final int ACTION_SYMBOLS = 4;
    public static final int ACTION_LETTERS = 5;
    public static final int ACTION_HIDE = 6;

    /** One panel key: either a character key (ch != 0,
     *  dispatched through keyForChar, with the panel's
     *  shift state applied to letters) or an action key. */
    public static final class KeySpec {
        public final char ch;
        public final int action;
        public final String label;

        private KeySpec(char ch, int action, String label) {
            this.ch = ch;
            this.action = action;
            this.label = label;
        }
    }

    private static KeySpec chr(char c) {
        return new KeySpec(c, ACTION_NONE, String.valueOf(c));
    }

    private static KeySpec act(int action, String label) {
        return new KeySpec((char) 0, action, label);
    }

    private static KeySpec[] row(String chars) {
        KeySpec[] out = new KeySpec[chars.length()];
        for (int i = 0; i < chars.length(); i++) {
            out[i] = chr(chars.charAt(i));
        }
        return out;
    }

    private static KeySpec[] join(KeySpec head, KeySpec[] mid, KeySpec tail) {
        KeySpec[] out = new KeySpec[mid.length + 2];
        out[0] = head;
        System.arraycopy(mid, 0, out, 1, mid.length);
        out[out.length - 1] = tail;
        return out;
    }

    /** Letter layer: digits, qwerty rows, shift and
     *  backspace flanking the bottom letter row, and a
     *  bottom row with the symbols toggle, comma, space,
     *  period, enter and hide. */
    public static final KeySpec[][] LETTER_ROWS = new KeySpec[][]{
            row("1234567890"),
            row("qwertyuiop"),
            row("asdfghjkl"),
            join(act(ACTION_SHIFT, "Shift"), row("zxcvbnm"),
                    act(ACTION_BACKSPACE, "Del")),
            new KeySpec[]{
                    act(ACTION_SYMBOLS, "?123"),
                    chr(','),
                    chr(' '),
                    chr('.'),
                    act(ACTION_ENTER, "Enter"),
                    act(ACTION_HIDE, "Hide"),
            },
    };

    /** Symbol layer: digits, the direct punctuation row,
     *  the shifted-symbol row (each char maps through
     *  keyForChar, which supplies the shift meta), and the
     *  same bottom row with the toggle returning to
     *  letters. */
    public static final KeySpec[][] SYMBOL_ROWS = new KeySpec[][]{
            row("1234567890"),
            row("-=[]\\;',./`"),
            row("!@#$%^&*()_+"),
            join(act(ACTION_LETTERS, "ABC"), row("~|:\"<>?{}"),
                    act(ACTION_BACKSPACE, "Del")),
            new KeySpec[]{
                    act(ACTION_LETTERS, "ABC"),
                    chr(','),
                    chr(' '),
                    chr('.'),
                    act(ACTION_ENTER, "Enter"),
                    act(ACTION_HIDE, "Hide"),
            },
    };

    /**
     * Map a character to {keyCode, metaState} for a
     * KeyEvent, or null when the character has no key.
     * Letters and digits use their dedicated keycodes;
     * shifted characters reuse the base keycode with
     * META_SHIFT_ON, which is how a hardware keyboard
     * reports them and how Blink derives the character.
     */
    public static int[] keyForChar(char c) {
        if (c >= 'a' && c <= 'z') {
            return new int[]{KeyEvent.KEYCODE_A + (c - 'a'), 0};
        }
        if (c >= 'A' && c <= 'Z') {
            return new int[]{KeyEvent.KEYCODE_A + (c - 'A'),
                    KeyEvent.META_SHIFT_ON};
        }
        if (c >= '0' && c <= '9') {
            return new int[]{KeyEvent.KEYCODE_0 + (c - '0'), 0};
        }
        switch (c) {
            case ' ':
                return new int[]{KeyEvent.KEYCODE_SPACE, 0};
            case '\n':
                return new int[]{KeyEvent.KEYCODE_ENTER, 0};
            case '-':
                return new int[]{KeyEvent.KEYCODE_MINUS, 0};
            case '_':
                return new int[]{KeyEvent.KEYCODE_MINUS, KeyEvent.META_SHIFT_ON};
            case '=':
                return new int[]{KeyEvent.KEYCODE_EQUALS, 0};
            case '+':
                return new int[]{KeyEvent.KEYCODE_EQUALS, KeyEvent.META_SHIFT_ON};
            case '[':
                return new int[]{KeyEvent.KEYCODE_LEFT_BRACKET, 0};
            case '{':
                return new int[]{KeyEvent.KEYCODE_LEFT_BRACKET, KeyEvent.META_SHIFT_ON};
            case ']':
                return new int[]{KeyEvent.KEYCODE_RIGHT_BRACKET, 0};
            case '}':
                return new int[]{KeyEvent.KEYCODE_RIGHT_BRACKET, KeyEvent.META_SHIFT_ON};
            case '\\':
                return new int[]{KeyEvent.KEYCODE_BACKSLASH, 0};
            case '|':
                return new int[]{KeyEvent.KEYCODE_BACKSLASH, KeyEvent.META_SHIFT_ON};
            case ';':
                return new int[]{KeyEvent.KEYCODE_SEMICOLON, 0};
            case ':':
                return new int[]{KeyEvent.KEYCODE_SEMICOLON, KeyEvent.META_SHIFT_ON};
            case '\'':
                return new int[]{KeyEvent.KEYCODE_APOSTROPHE, 0};
            case '"':
                return new int[]{KeyEvent.KEYCODE_APOSTROPHE, KeyEvent.META_SHIFT_ON};
            case ',':
                return new int[]{KeyEvent.KEYCODE_COMMA, 0};
            case '<':
                return new int[]{KeyEvent.KEYCODE_COMMA, KeyEvent.META_SHIFT_ON};
            case '.':
                return new int[]{KeyEvent.KEYCODE_PERIOD, 0};
            case '>':
                return new int[]{KeyEvent.KEYCODE_PERIOD, KeyEvent.META_SHIFT_ON};
            case '/':
                return new int[]{KeyEvent.KEYCODE_SLASH, 0};
            case '?':
                return new int[]{KeyEvent.KEYCODE_SLASH, KeyEvent.META_SHIFT_ON};
            case '`':
                return new int[]{KeyEvent.KEYCODE_GRAVE, 0};
            case '~':
                return new int[]{KeyEvent.KEYCODE_GRAVE, KeyEvent.META_SHIFT_ON};
            case '!':
                return new int[]{KeyEvent.KEYCODE_1, KeyEvent.META_SHIFT_ON};
            case '@':
                return new int[]{KeyEvent.KEYCODE_2, KeyEvent.META_SHIFT_ON};
            case '#':
                return new int[]{KeyEvent.KEYCODE_3, KeyEvent.META_SHIFT_ON};
            case '$':
                return new int[]{KeyEvent.KEYCODE_4, KeyEvent.META_SHIFT_ON};
            case '%':
                return new int[]{KeyEvent.KEYCODE_5, KeyEvent.META_SHIFT_ON};
            case '^':
                return new int[]{KeyEvent.KEYCODE_6, KeyEvent.META_SHIFT_ON};
            case '&':
                return new int[]{KeyEvent.KEYCODE_7, KeyEvent.META_SHIFT_ON};
            case '*':
                return new int[]{KeyEvent.KEYCODE_8, KeyEvent.META_SHIFT_ON};
            case '(':
                return new int[]{KeyEvent.KEYCODE_9, KeyEvent.META_SHIFT_ON};
            case ')':
                return new int[]{KeyEvent.KEYCODE_0, KeyEvent.META_SHIFT_ON};
            default:
                return null;
        }
    }

    /** The DOWN/UP pair for one key press. Both events
     *  carry the keycode and meta state; the UP shares the
     *  DOWN's downTime, as a real key release does. */
    public static KeyEvent[] buildKeyEvents(int keyCode, int metaState, long downTime) {
        KeyEvent down = new KeyEvent(downTime, downTime,
                KeyEvent.ACTION_DOWN, keyCode, 0, metaState);
        KeyEvent up = new KeyEvent(downTime, downTime,
                KeyEvent.ACTION_UP, keyCode, 0, metaState);
        return new KeyEvent[]{down, up};
    }

    /** Dispatch one key press into a view as a DOWN/UP
     *  pair (the hardware-keyboard path). Returns true
     *  when the view consumed the DOWN. */
    public static boolean dispatchToView(View view, int keyCode, int metaState) {
        if (view == null) {
            return false;
        }
        long now = android.os.SystemClock.uptimeMillis();
        KeyEvent[] events = buildKeyEvents(keyCode, metaState, now);
        boolean consumed = view.dispatchKeyEvent(events[0]);
        view.dispatchKeyEvent(events[1]);
        return consumed;
    }
}
