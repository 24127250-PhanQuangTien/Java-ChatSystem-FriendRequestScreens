import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class FriendRequestFrame extends JFrame {

    private static final Color PRIMARY      = new Color(0x4F46E5);
    private static final Color PRIMARY_DARK = new Color(0x4338CA);
    private static final Color ACCENT       = new Color(0x06B6D4);
    private static final Color TEXT_DARK    = new Color(0x111827);
    private static final Color TEXT_GRAY    = new Color(0x6B7280);
    private static final Color BORDER_GRAY  = new Color(0xD1D5DB);
    private static final Color ERROR_RED    = new Color(0xDC2626);
    private static final Color GREEN        = new Color(0x16A34A);
    private static final Font  FONT_BASE    = new Font("Segoe UI", Font.PLAIN, 14);

    private enum Status { NONE, SENT, INCOMING, FRIEND }

    private static class User {
        final String name;
        final String username;
        Status status;
        String message;
        String time;

        User(String name, String username, Status status, String message, String time) {
            this.name = name;
            this.username = username;
            this.status = status;
            this.message = message;
            this.time = time;
        }
    }

    private final List<User> allUsers = new ArrayList<>();

    private CardLayout cardLayout;
    private JPanel cards;
    private TabButton tabSearch, tabRequests, tabFriends;
    private PlaceholderTextField txtSearch, txtMessage;
    private JPanel searchList, requestList, friendList;
    private JLabel lblToast;
    private Timer toastTimer;

    public FriendRequestFrame() {
        setTitle("ChatApp - Kết bạn");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 780);
        setLocationRelativeTo(null);
        setResizable(false);

        loadSampleData();

        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);
        add(buildCards(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        toastTimer = new Timer(3000, e -> {
            lblToast.setText(" ");
            lblToast.setOpaque(false);
            lblToast.repaint();
        });
        toastTimer.setRepeats(false);

        selectTab("search");
        refreshAll();
    }

    private void loadSampleData() {
        allUsers.add(new User("Nguyễn Minh Anh", "minhanh", Status.NONE, "", ""));
        allUsers.add(new User("Trần Quốc Bảo", "quocbao", Status.NONE, "", ""));
        allUsers.add(new User("Lê Thu Hà", "thuha", Status.NONE, "", ""));
        allUsers.add(new User("Phạm Đức Huy", "duchuy", Status.NONE, "", ""));
        allUsers.add(new User("Võ Khánh Linh", "khanhlinh", Status.INCOMING,
                "Chào bạn, mình học chung lớp Java nè!", "5 phút trước"));
        allUsers.add(new User("Đặng Hoàng Nam", "hoangnam", Status.INCOMING,
                "Kết bạn nhé, mình thấy bạn trong nhóm đồ án.", "2 giờ trước"));
        allUsers.add(new User("Bùi Thanh Tâm", "thanhtam", Status.INCOMING,
                "Hi, cho mình làm quen với!", "Hôm qua"));
        allUsers.add(new User("Ngô Gia Hân", "giahan", Status.FRIEND, "", ""));
        allUsers.add(new User("Hoàng Anh Tuấn", "anhtuan", Status.FRIEND, "", ""));
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());

        GradientPanel banner = new GradientPanel();
        banner.setLayout(new BoxLayout(banner, BoxLayout.Y_AXIS));
        banner.setBorder(new EmptyBorder(18, 22, 16, 22));
        banner.setPreferredSize(new Dimension(100, 92));

        JLabel title = new JLabel("Bạn bè");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Tìm kiếm, gửi và quản lý lời mời kết bạn");
        sub.setFont(FONT_BASE);
        sub.setForeground(new Color(255, 255, 255, 210));
        banner.add(title);
        banner.add(Box.createVerticalStrut(4));
        banner.add(sub);

        JPanel tabBar = new JPanel(new GridLayout(1, 3));
        tabBar.setBackground(Color.WHITE);
        tabBar.setPreferredSize(new Dimension(100, 46));
        tabBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xE5E7EB)));

        tabSearch = new TabButton("Thêm bạn");
        tabRequests = new TabButton("Lời mời");
        tabFriends = new TabButton("Bạn bè");
        tabSearch.addActionListener(e -> selectTab("search"));
        tabRequests.addActionListener(e -> selectTab("requests"));
        tabFriends.addActionListener(e -> selectTab("friends"));
        tabBar.add(tabSearch);
        tabBar.add(tabRequests);
        tabBar.add(tabFriends);

        header.add(banner, BorderLayout.NORTH);
        header.add(tabBar, BorderLayout.SOUTH);
        return header;
    }

    private void selectTab(String name) {
        cardLayout.show(cards, name);
        tabSearch.setSelectedTab(name.equals("search"));
        tabRequests.setSelectedTab(name.equals("requests"));
        tabFriends.setSelectedTab(name.equals("friends"));
    }

    private JPanel buildCards() {
        cardLayout = new CardLayout();
        cards = new JPanel(cardLayout);
        cards.setBackground(Color.WHITE);

        requestList = createListPanel();
        friendList = createListPanel();

        cards.add(buildSearchTab(), "search");
        cards.add(createScroll(requestList), "requests");
        cards.add(createScroll(friendList), "friends");
        return cards;
    }

    private JPanel buildSearchTab() {
        JPanel tab = new JPanel(new BorderLayout());
        tab.setBackground(Color.WHITE);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(18, 18, 12, 18));

        txtSearch = new PlaceholderTextField("Tìm theo tên hoặc @username");
        JButton btnSearch = createFlatButton("Tìm");
        btnSearch.addActionListener(e -> refreshSearch());
        txtSearch.addActionListener(e -> refreshSearch());
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e)  { refreshSearch(); }
            @Override public void removeUpdate(DocumentEvent e)  { refreshSearch(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshSearch(); }
        });

        txtMessage = new PlaceholderTextField("Lời nhắn kèm theo (không bắt buộc)");

        form.add(fieldLabel("Tìm người dùng"));
        form.add(Box.createVerticalStrut(6));
        form.add(new InputBox(txtSearch, btnSearch));
        form.add(Box.createVerticalStrut(14));
        form.add(fieldLabel("Lời nhắn gửi kèm lời mời"));
        form.add(Box.createVerticalStrut(6));
        form.add(new InputBox(txtMessage, null));

        searchList = createListPanel();

        tab.add(form, BorderLayout.NORTH);
        tab.add(createScroll(searchList), BorderLayout.CENTER);
        return tab;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        lblToast = new JLabel(" ", SwingConstants.CENTER);
        lblToast.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblToast.setBorder(new EmptyBorder(11, 18, 11, 18));
        bar.add(lblToast, BorderLayout.CENTER);
        return bar;
    }

    private void refreshAll() {
        refreshSearch();
        refreshRequests();
        refreshFriends();
        tabRequests.setText("Lời mời (" + countByStatus(Status.INCOMING) + ")");
        tabFriends.setText("Bạn bè (" + countByStatus(Status.FRIEND) + ")");
    }

    private void refreshSearch() {
        String raw = txtSearch.getText().trim();
        String q = normalize(raw).replaceFirst("^@", "");
        searchList.removeAll();

        if (q.isEmpty()) {
            searchList.add(createEmptyState("Nhập tên hoặc username để tìm bạn mới"));
        } else {
            int found = 0;
            for (User u : allUsers) {
                if (normalize(u.name).contains(q) || normalize(u.username).contains(q)) {
                    searchList.add(createSearchRow(u));
                    found++;
                }
            }
            if (found == 0) {
                searchList.add(createEmptyState("Không tìm thấy người dùng \"" + raw + "\""));
            }
        }
        searchList.add(Box.createVerticalGlue());
        searchList.revalidate();
        searchList.repaint();
    }

    private void refreshRequests() {
        requestList.removeAll();
        int n = 0;
        for (User u : allUsers) {
            if (u.status == Status.INCOMING) {
                requestList.add(createRequestRow(u));
                n++;
            }
        }
        if (n == 0) requestList.add(createEmptyState("Bạn không có lời mời kết bạn nào"));
        requestList.add(Box.createVerticalGlue());
        requestList.revalidate();
        requestList.repaint();
    }

    private void refreshFriends() {
        friendList.removeAll();
        int n = 0;
        for (User u : allUsers) {
            if (u.status == Status.FRIEND) {
                friendList.add(createFriendRow(u));
                n++;
            }
        }
        if (n == 0) friendList.add(createEmptyState("Bạn chưa có người bạn nào"));
        friendList.add(Box.createVerticalGlue());
        friendList.revalidate();
        friendList.repaint();
    }

    private int countByStatus(Status s) {
        int n = 0;
        for (User u : allUsers) if (u.status == s) n++;
        return n;
    }

    // ====== Hành động ======
    private void sendRequest(User u) {
        String msg = txtMessage.getText().trim();
        if (msg.length() > 100) {
            showToast("Lời nhắn tối đa 100 ký tự.", false);
            txtMessage.requestFocus();
            return;
        }
        u.status = Status.SENT;
        u.message = msg;
        txtMessage.setText("");
        refreshAll();
        showToast("Đã gửi lời mời kết bạn tới " + u.name + ".", true);
    }

    private void withdrawRequest(User u) {
        u.status = Status.NONE;
        refreshAll();
        showToast("Đã thu hồi lời mời gửi tới " + u.name + ".", true);
    }

    private void acceptRequest(User u) {
        u.status = Status.FRIEND;
        refreshAll();
        showToast("Bạn và " + u.name + " đã trở thành bạn bè!", true);
    }

    private void declineRequest(User u) {
        int choice = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn từ chối lời mời của " + u.name + "?",
                "Từ chối lời mời", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) return;
        u.status = Status.NONE;
        refreshAll();
        showToast("Đã từ chối lời mời của " + u.name + ".", true);
    }

    private void showToast(String msg, boolean success) {
        lblToast.setText(msg);
        lblToast.setBackground(success ? new Color(0xDCFCE7) : new Color(0xFEE2E2));
        lblToast.setForeground(success ? new Color(0x166534) : ERROR_RED);
        lblToast.setOpaque(true);
        lblToast.repaint();
        toastTimer.restart();
    }

    private JPanel baseRow(User u, int height) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF3F4F6)),
                new EmptyBorder(12, 18, 12, 18)));
        row.setPreferredSize(new Dimension(100, height));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel avatarWrap = new JPanel(new GridBagLayout());
        avatarWrap.setOpaque(false);
        avatarWrap.add(new AvatarIcon(u.name, 48));
        row.add(avatarWrap, BorderLayout.WEST);
        return row;
    }

    private JPanel createNameBlock(User u) {
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        info.add(label(u.name, new Font("Segoe UI", Font.BOLD, 15), TEXT_DARK));
        info.add(label("@" + u.username, new Font("Segoe UI", Font.PLAIN, 13), TEXT_GRAY));
        return info;
    }

    private JPanel createSearchRow(User u) {
        JPanel row = baseRow(u, 76);
        row.add(createNameBlock(u), BorderLayout.CENTER);
        row.add(centered(createSearchAction(u)), BorderLayout.EAST);
        return row;
    }

    private JComponent createSearchAction(User u) {
        switch (u.status) {
            case NONE: {
                RoundedButton b = new RoundedButton("Kết bạn", PRIMARY, PRIMARY_DARK, Color.WHITE);
                b.setPreferredSize(new Dimension(100, 36));
                b.addActionListener(e -> sendRequest(u));
                return b;
            }
            case SENT: {
                RoundedButton b = new RoundedButton("Thu hồi", new Color(0xE5E7EB),
                        new Color(0xD1D5DB), new Color(0x374151));
                b.setPreferredSize(new Dimension(100, 36));
                b.addActionListener(e -> withdrawRequest(u));
                return b;
            }
            case INCOMING:
                return label("Chờ bạn phản hồi", new Font("Segoe UI", Font.BOLD, 13), PRIMARY);
            default:
                return label("Bạn bè", new Font("Segoe UI", Font.BOLD, 13), GREEN);
        }
    }

    private JPanel createRequestRow(User u) {
        JPanel row = baseRow(u, 132);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JPanel nameRow = new JPanel(new BorderLayout());
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        nameRow.add(label(u.name, new Font("Segoe UI", Font.BOLD, 15), TEXT_DARK), BorderLayout.WEST);
        nameRow.add(label(u.time, new Font("Segoe UI", Font.PLAIN, 12), TEXT_GRAY), BorderLayout.EAST);

        String msg = u.message.isEmpty() ? "(Không có lời nhắn)" : truncate(u.message, 46);
        JLabel lblMsg = label(msg, new Font("Segoe UI", Font.PLAIN, 13), new Color(0x4B5563));
        lblMsg.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedButton btnAccept = new RoundedButton("Chấp nhận", PRIMARY, PRIMARY_DARK, Color.WHITE);
        RoundedButton btnDecline = new RoundedButton("Từ chối", new Color(0xE5E7EB),
                new Color(0xD1D5DB), new Color(0x374151));
        Dimension btnSize = new Dimension(104, 34);
        for (RoundedButton b : new RoundedButton[]{btnAccept, btnDecline}) {
            b.setPreferredSize(btnSize);
            b.setMaximumSize(btnSize);
        }
        btnAccept.addActionListener(e -> acceptRequest(u));
        btnDecline.addActionListener(e -> declineRequest(u));

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.X_AXIS));
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(btnAccept);
        buttons.add(Box.createHorizontalStrut(10));
        buttons.add(btnDecline);
        buttons.add(Box.createHorizontalGlue());

        info.add(nameRow);
        info.add(Box.createVerticalStrut(4));
        info.add(lblMsg);
        info.add(Box.createVerticalStrut(12));
        info.add(buttons);

        row.add(info, BorderLayout.CENTER);
        return row;
    }

    private JPanel createFriendRow(User u) {
        JPanel row = baseRow(u, 76);
        row.add(createNameBlock(u), BorderLayout.CENTER);
        row.add(centered(label("Bạn bè", new Font("Segoe UI", Font.BOLD, 13), GREEN)), BorderLayout.EAST);
        return row;
    }

    private JPanel createListPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        return p;
    }

    private JScrollPane createScroll(JPanel view) {
        JScrollPane sp = new JScrollPane(view,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private JLabel createEmptyState(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(FONT_BASE);
        l.setForeground(TEXT_GRAY);
        l.setBorder(new EmptyBorder(50, 18, 50, 18));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        return l;
    }

    private JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = label(text, new Font("Segoe UI", Font.BOLD, 13), TEXT_DARK);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JPanel centered(JComponent c) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.add(c);
        return p;
    }

    private JButton createFlatButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setForeground(PRIMARY);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    private static String normalize(String s) {
        String t = Normalizer.normalize(s.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return t.replace('đ', 'd');
    }

    private static class GradientPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), ACCENT));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    private static class TabButton extends JButton {
        private boolean selected = false;

        TabButton(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        void setSelectedTab(boolean s) { selected = s; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(selected ? PRIMARY : TEXT_GRAY);
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            if (selected) {
                g2.setColor(PRIMARY);
                g2.fillRect(0, getHeight() - 3, getWidth(), 3);
            }
            g2.dispose();
        }
    }

    private static class AvatarIcon extends JComponent {
        private static final Color[] PALETTE = {
                new Color(0x6366F1), new Color(0x06B6D4), new Color(0xF59E0B), new Color(0xEC4899),
                new Color(0x10B981), new Color(0x8B5CF6), new Color(0xEF4444)
        };
        private final String initial;
        private final Color color;
        private final int size;

        AvatarIcon(String name, int size) {
            this.size = size;
            String[] parts = name.trim().split("\\s+");
            this.initial = parts[parts.length - 1].substring(0, 1).toUpperCase();
            this.color = PALETTE[Math.abs(name.hashCode()) % PALETTE.length];
            setPreferredSize(new Dimension(size, size));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(0, 0, size, size);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, (int) (size * 0.42)));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initial, (size - fm.stringWidth(initial)) / 2,
                    (size - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    private static void drawPlaceholder(Graphics g, JTextComponent c, String text) {
        if (c.getDocument().getLength() > 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(new Color(0x9CA3AF));
        g2.setFont(c.getFont());
        FontMetrics fm = g2.getFontMetrics();
        int y = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(text, c.getInsets().left, y);
        g2.dispose();
    }

    private static class PlaceholderTextField extends JTextField {
        private final String placeholder;

        PlaceholderTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(FONT_BASE);
            setForeground(TEXT_DARK);
            setCaretColor(PRIMARY);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawPlaceholder(g, this, placeholder);
        }
    }

    private static class InputBox extends JPanel {
        private boolean focused = false;

        InputBox(JTextField field, JComponent trailing) {
            super(new BorderLayout(6, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(0, 14, 0, 10));
            setPreferredSize(new Dimension(300, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);

            field.setBorder(null);
            field.setOpaque(false);
            add(field, BorderLayout.CENTER);
            if (trailing != null) add(trailing, BorderLayout.EAST);

            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true;  repaint(); }
                @Override public void focusLost(FocusEvent e)   { focused = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(focused ? Color.WHITE : new Color(0xF9FAFB));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setStroke(new BasicStroke(focused ? 2f : 1f));
            g2.setColor(focused ? PRIMARY : BORDER_GRAY);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
        }
    }

    private static class RoundedButton extends JButton {
        private final Color bg, hoverBg, fg;
        private boolean hover = false;

        RoundedButton(String text, Color bg, Color hoverBg, Color fg) {
            super(text);
            this.bg = bg;
            this.hoverBg = hoverBg;
            this.fg = fg;
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true;  repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(getModel().isPressed() || hover ? hoverBg : bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(fg);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FriendRequestFrame().setVisible(true));
    }
}