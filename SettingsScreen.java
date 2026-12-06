package pl.antke.anarchiaping.gui;

import pl.antke.anarchiaping.compat.Gfx;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import pl.antke.anarchiaping.AnarchiaPing;
import pl.antke.anarchiaping.compat.PasswordMask;
import pl.antke.anarchiaping.compat.TextScale;
import pl.antke.anarchiaping.core.Invite;
import pl.antke.anarchiaping.core.Lobby;
import pl.antke.anarchiaping.core.Settings;
import pl.antke.anarchiaping.hud.PingHud;
import pl.antke.anarchiaping.net.ConnectionState;
import pl.antke.anarchiaping.net.RelayClient;
import pl.antke.anarchiaping.net.UpdateCheck;
import pl.antke.anarchiaping.proto.ErrorCode;
import pl.antke.anarchiaping.proto.Message;
import pl.antke.anarchiaping.proto.PingMode;
import pl.antke.anarchiaping.proto.PingType;
import pl.antke.anarchiaping.proto.Protocol;
import pl.antke.anarchiaping.proto.Role;

public final class SettingsScreen extends Screen {
   private static final int WIN_W = 420;
   private static final int WIN_H = 280;
   private static final int NAV_W = 112;
   private static final int NAV_W_SMALL = 104;
   private static final int PAD = 12;
   private static final int LABEL = 12;
   private static final int FIELD_H = 20;
   private static final int HEADER = 32;
   private static final int TAB_H = 28;
   private static final int SECTION_GAP = 12;
   private static final int SEC_LABEL = 13;
   private static final int ROW_H = 24;
   private static final int LIST_STEP = 24;
   private static final int PREVIEW_H = 56;
   private static final int SMALL_BTN = 52;
   private static final int GAP = 8;
   private static final int TILE_H = 40;
   private static final int TILE_BTN = 16;
   private static final int HEADS = 4;
   private static final int MEMBER_H = 18;
   private static final int MEMBER_STEP = 20;
   private static final int LOG_LINES = 4;
   private static final int[] LIMITS = new int[]{4, 8, 16, 32};
   private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());
   private static final String PREVIEW_DISTANCE = "84m";
   private static final String PREVIEW_SEP = " - ";
   private static final String PREVIEW_AGO = "12s";
   private static final Component BRAND = Component.literal("Anarchia Ping");
   private static final Component EMPTY_HINT = Component.translatable("anarchiaping.empty.hint");
   private static final Component EMPTY_JOIN = Component.translatable("anarchiaping.empty.join");
   private static final Component EMPTY_CREATE = Component.translatable("anarchiaping.empty.create");
   private static final Component LEAVE_CONFIRM = Component.translatable("anarchiaping.team.leave_confirm");
   private static final int EMPTY_H = 120;
   private static final Component TEAM_EMPTY = Component.translatable("anarchiaping.settings.team_empty");
   private static final Component TEAMS_NONE = Component.translatable("anarchiaping.settings.teams_none");
   private static final Component TEAMS_NONE_HINT = Component.translatable("anarchiaping.settings.teams_none_hint");
   private static final Component ADD = Component.translatable("anarchiaping.modal.add");
   private static final Component ADD_HINT = Component.translatable("anarchiaping.modal.add_hint");
   private static final Component JOIN_TEAM = Component.translatable("anarchiaping.modal.join_team");
   private static final Component JOIN_HINT = Component.translatable("anarchiaping.modal.join_hint");
   private static final Component CREATE_TEAM = Component.translatable("anarchiaping.modal.create_team");
   private static final Component CREATE_HINT = Component.translatable("anarchiaping.modal.create_hint");
   private static final Component CANCEL = Component.translatable("anarchiaping.modal.cancel");
   private static final Component CHANNEL = Component.translatable("anarchiaping.settings.channel");
   private static final Component PASSWORD = Component.translatable("anarchiaping.settings.password");
   private static final Component FORGET = Component.translatable("anarchiaping.settings.forget");
   private static final Component OFFLINE = Component.translatable("anarchiaping.settings.offline");
   private static final Component OFF_SERVER = Component.translatable("anarchiaping.settings.off_server");
   private static final Component OFF_ANARCHIA = Component.translatable("anarchiaping.settings.off_anarchia");
   private static final Component STATE_ON = Component.translatable("anarchiaping.state.connected");
   private static final Component STATE_WAIT = Component.translatable("anarchiaping.state.connecting");
   private static final Component STATE_OFF = Component.translatable("anarchiaping.state.disconnected");
   private static final Component CREATE = Component.translatable("anarchiaping.settings.create_or_join");
   private static final Component BACK = Component.translatable("anarchiaping.settings.back");
   private static final Component INVITE = Component.translatable("anarchiaping.settings.invite");
   private static final Component LEAVE = Component.translatable("anarchiaping.team.leave");
   private static final Component KICK = Component.translatable("anarchiaping.team.kick");
   private static final Component MAKE_ADMIN = Component.translatable("anarchiaping.team.make_admin");
   private static final Component DROP_ADMIN = Component.translatable("anarchiaping.team.drop_admin");
   private static final Component MUTE_PLAYER = Component.translatable("anarchiaping.team.mute_player");
   private static final Component UNMUTE_PLAYER = Component.translatable("anarchiaping.team.unmute_player");
   private static final Component ADMIN_TAG = Component.translatable("anarchiaping.team.admin_tag");
   private static final Component OWNER_TAG = Component.translatable("anarchiaping.team.owner_tag");
   private static final Component LOG = Component.translatable("anarchiaping.team.log");
   private static final Component LOG_EMPTY = Component.translatable("anarchiaping.team.log_empty");
   private static final Component DEFAULT = Component.translatable("anarchiaping.settings.default");
   private static final Component SET_DEFAULT = Component.translatable("anarchiaping.settings.set_default");
   private static final Component TEAM_ON = Component.translatable("anarchiaping.settings.team_active").withColor(1096065);
   private static final Component TEAM_OFF = Component.translatable("anarchiaping.settings.team_muted").withColor(15680580);
   private static final Component TEAM_OFF_HINT = Component.translatable("anarchiaping.settings.team_muted_hint");
   private SettingsScreen.Category category = SettingsScreen.Category.TEAMS;
   private int winX;
   private int winY;
   private int winW;
   private int winH;
   private int navW;
   private int cx;
   private int cw;
   private int top;
   private int bottom;
   private boolean preview;
   private int channelY;
   private int passwordY;
   private int statusY;
   private int previewY;
   private int colorSection = -1;
   private FlatColorPicker colorPicker;
   private String nick = "";
   private String draftChannel = "";
   private String draftPassword = "";
   private boolean form;
   private String detail;
   private boolean confirmDelete;
   private String confirmLeave;
   private String loggedFor;
   private int shownSig;
   private EditBox channel;
   private EditBox password;
   private int tileCount;
   private int tileW;
   private int tileH;
   private int createW;
   private int emptyY = -1;
   private final int[] tileNameW = new int[5];
   private final int[] tileHeadsX = new int[5];
   private final int[] tileX = new int[5];
   private final int[] tileY = new int[5];
   private final FlatHit[] tileHit = new FlatHit[5];
   private final FlatHit[] leaveHit = new FlatHit[5];
   private final boolean[] tileLeave = new boolean[5];
   private final int[] tileInfoW = new int[5];
   private final boolean[] tileBadge = new boolean[5];
   private final List<Component> tileName = new ArrayList<>();
   private final List<Component> tileInfo = new ArrayList<>();
   private final List<Component> tileMore = new ArrayList<>();
   private final List<List<String>> tileMembers = new ArrayList<>();
   private final List<Role> tileRole = new ArrayList<>();
   private Component detailName;
   private Role detailRole;
   private List<String> detailMembers = List.of();
   private List<String> detailOwners = List.of();
   private List<String> detailAnarchia = List.of();
   private Set<String> detailOffline = Set.of();
   private List<String> detailAdmins = List.of();
   private int listY;
   private int listShown;
   private int listScroll;
   private int listMax;
   private int listRows;
   private int formY = -1;
   private int formH;
   private int formX;
   private int formW;
   private int mode;
   private int statusX;
   private int statusW;
   private FlatHit plusHit;
   private List<FormattedCharSequence> formHint = List.of();
   private int keysY;
   private int secCount;
   private final int[] secY = new int[3];
   private final int[] secRows = new int[3];
   private final Component[] secLabel = new Component[3];
   private final String[][] secChars = new String[3][];
   private int[] muteX = new int[0];
   private FlatHit[] muteHit = new FlatHit[0];
   private int logY = -1;
   private List<Message.LogEntry> shownLog;
   private List<Component> logLines = List.of();
   private List<FormattedCharSequence> statusLines = List.of();
   private List<FormattedCharSequence> keysHint = List.of();
   private Component[] keyNames = new Component[0];
   private Component[] keyBound = new Component[0];
   private int[] keyBoundW = new int[0];
   private int statusColor = -3883290;
   private Component stateText = STATE_OFF;
   private int stateColor = -770210;
   private boolean dirty = true;
   private ConnectionState shownState;
   private long shownRetry;
   private ErrorCode shownError;
   private List<String> shownMembers;
   private Component localError;
   private boolean passwordShown;
   private int segY;
   private int errY;
   private Component shownErr;
   private FormattedCharSequence errLine;
   private Component toastText;
   private long toastAt;
   private String shownUpdate;
   private Component updateText;

   public SettingsScreen() {
      super(Component.translatable("anarchiaping.settings.title"));
      this.form = false;
   }

   protected void init() {
      Settings s = AnarchiaPing.SETTINGS;
      Minecraft mc = Minecraft.getInstance();
      Font tr = mc.font;
      this.nick = mc.getUser().getName();
      this.winW = Math.min(420, this.width - 16);
      this.winH = Math.min(280, this.height - 16);
      this.winX = (this.width - this.winW) / 2;
      this.winY = (this.height - this.winH) / 2;
      this.preview = this.winH == 280;
      this.navW = this.winW == 420 ? 112 : 104;
      this.cx = this.winX + this.navW + 12;
      this.cw = this.winW - this.navW - 24;
      this.top = this.winY + 32 + 12;
      this.bottom = this.winY + this.winH - 12;
      this.statusY = this.bottom - 20;
      int ny = this.top;
      int tabH = Math.max(20, Math.min(28, (this.winH - 32 - 12 - 36) / SettingsScreen.Category.values().length - 4));

      for (SettingsScreen.Category c : this.form ? new SettingsScreen.Category[0] : SettingsScreen.Category.values()) {
         this.addRenderableWidget(new FlatTab(this.winX + 6, ny, this.navW - 12, tabH, c.label, Icons.Kind.valueOf(c.name()), c == this.category, () -> {
            this.category = c;
            this.rebuild();
         }));
         ny += tabH + 4;
      }

      this.channel = null;
      this.password = null;
      this.tileCount = 0;
      this.logY = -1;
      this.listShown = 0;
      this.listMax = 0;
      this.formY = -1;
      this.secCount = 0;
      this.colorSection = -1;
      this.colorPicker = null;
      this.plusHit = null;
      this.statusX = this.cx;
      this.statusW = this.cw;
      switch (this.category) {
         case TEAMS:
            if (this.detail != null && s.team(this.detail) == null) {
               this.detail = null;
            }

            if (this.form) {
               this.modalPage(tr);
            } else if (this.detail != null) {
               this.detailPage(s, tr);
            } else {
               this.gridPage(s, tr);
            }
            break;
         case MARKERS:
            this.markersPage(s);
            break;
         case VISIBILITY:
            this.visibilityPage(s);
            break;
         case NOTIFICATIONS:
            this.notificationsPage(s);
            break;
         case KEYS:
            this.keysPage(tr);
      }

      this.shownSig = teamsSig();
      this.dirty = true;
   }

   private void gridPage(Settings s, Font tr) {
      int n = s.teams.size();
      this.tileCount = n;
      this.tileW = this.cw;
      this.tileH = 40;
      if (n > 0) {
         this.plusHit = (FlatHit)this.addRenderableWidget(new FlatHit(this.cx + this.cw - 20, this.winY + 6, 20, 20, ADD, () -> this.openModal(1)));
      }

      this.tileName.clear();
      this.tileInfo.clear();
      this.tileMore.clear();
      this.tileMembers.clear();
      this.tileRole.clear();
      this.emptyY = n == 0 ? this.top + 8 : -1;
      if (n == 0) {
         int ebw = 104;
         int ebx = this.cx + this.cw / 2 - ebw - 4;
         int eby = this.emptyY + 120 - 12 - 20;
         this.addRenderableWidget(new FlatButton(ebx, eby, ebw, 20, EMPTY_JOIN, FlatButton.Style.SECONDARY, () -> this.openModal(1)));
         this.addRenderableWidget(new FlatButton(ebx + ebw + 8, eby, ebw, 20, EMPTY_CREATE, FlatButton.Style.PRIMARY, () -> this.openModal(2)));
      }

      int y = this.top;
      int bw = 16 + Math.max(Math.max(tr.width(TEAM_ON), tr.width(TEAM_OFF)), Math.max(tr.width(DEFAULT), tr.width(SET_DEFAULT)));

      for (int i = 0; i < this.tileCount; i++) {
         int tx = this.cx;
         int ty = y + i * (this.tileH + 8);
         this.tileX[i] = tx;
         this.tileY[i] = ty;
         Settings.Team t = s.teams.get(i);
         boolean active = t.channel.equals(s.activeTeam);
         int by = ty + this.tileH - 8 - 16;
         boolean leaving = t.channel.equals(this.confirmLeave);
         this.leaveHit[i] = (FlatHit)this.addRenderableWidget(new FlatHit(tx + this.tileW - 8 - 16, by, 16, 16, LEAVE, () -> {
            if (t.channel.equals(this.confirmLeave)) {
               this.localError = null;
               AnarchiaPing.removeTeam(t);
               this.confirmLeave = null;
            } else {
               this.confirmLeave = t.channel;
            }

            this.rebuild();
         }));
         int btnX = tx + this.tileW - 8 - 16 - 6 - 2 * bw - 4;
         if (!leaving) {
            this.addRenderableWidget(new FlatButton(btnX, by, bw, 16, t.muted ? TEAM_OFF : TEAM_ON, FlatButton.Style.SECONDARY, () -> this.toggleMute(t)));
            FlatButton def = (FlatButton)this.addRenderableWidget(
               new FlatButton(tx + this.tileW - 8 - 16 - 6 - bw, by, bw, 16, active ? DEFAULT : SET_DEFAULT, FlatButton.Style.SECONDARY, () -> {
                  AnarchiaPing.setActiveTeam(t.channel);
                  this.rebuild();
               })
            );
            def.active = !t.muted;
         }

         this.tileHit[i] = (FlatHit)this.addRenderableWidget(new FlatHit(tx, ty, this.tileW, this.tileH, Component.literal(t.channel), () -> {
            this.detail = t.channel;
            this.listScroll = 0;
            this.confirmDelete = false;
            this.localError = null;
            this.rebuild();
         }));
         List<String> members = AnarchiaPing.TEAM_MEMBERS.getOrDefault(t.channel, List.of());
         Integer limit = AnarchiaPing.TEAM_LIMIT.get(t.channel);
         Component more = members.size() > 4 ? Component.literal("+" + (members.size() - 4)) : null;
         int headsW = Math.min(4, members.size()) * 12 + (more == null ? 0 : 2 + tr.width(more));
         this.tileHeadsX[i] = tx + this.tileW - 8 - headsW;
         Component name = Component.literal(tr.plainSubstrByWidth(t.channel, this.tileW - 16 - 14 - headsW - 8)).withStyle(ChatFormatting.BOLD);
         this.tileNameW[i] = tr.width(name);
         this.tileName.add(name);
         Component info = (Component)(leaving
            ? LEAVE_CONFIRM
            : (
               t.muted
                  ? TEAM_OFF_HINT
                  : Component.translatable("anarchiaping.settings.members_count", new Object[]{members.size(), limit == null ? 32 : limit})
            ));
         int infoMax = (leaving ? tx + this.tileW - 8 - 16 - 6 : btnX - 6) - (tx + 8) - (!leaving && !t.muted ? 12 : 0);
         if (tr.width(info) > infoMax) {
            info = Component.literal(tr.plainSubstrByWidth(info.getString(), infoMax - tr.width("...")) + "...");
         }

         this.tileLeave[i] = leaving;
         this.tileInfo.add(info);
         this.tileInfoW[i] = tr.width(info);
         this.tileBadge[i] = !leaving && !t.muted;
         this.tileMore.add(more);
         this.tileMembers.add(members);
         this.tileRole.add(AnarchiaPing.TEAM_ROLE.get(t.channel));
      }
   }

   private void openModal(int m) {
      this.form = true;
      this.mode = m;
      this.localError = null;
      if (m == 2 && this.draftPassword.isEmpty()) {
         this.draftPassword = Invite.randomPassword();
      }

      this.rebuild();
   }

   private void modalPage(Font tr) {
      if (this.mode == 0) {
         this.mode = 1;
      }

      this.formW = Math.min(320, this.width - 16);
      int iw = this.formW - 24;
      int ih = 32;
      this.formHint = tr.split(this.mode == 1 ? JOIN_HINT : CREATE_HINT, iw);
      int hint = Math.min(2, this.formHint.size()) * 10;
      this.formH = 42 + hint + 10 + 2 * (12 + ih) + 12 + 16 + 22 + 12;
      this.formX = (this.width - this.formW) / 2;
      this.formY = Math.max(4, (this.height - this.formH) / 2);
      int ix = this.formX + 12;
      this.segY = this.formY + 12;
      int half = iw / 2;
      this.addRenderableWidget(
         new FlatButton(
            ix + 2, this.segY + 2, half - 2, 18, JOIN_TEAM, this.mode == 1 ? FlatButton.Style.PRIMARY : FlatButton.Style.GHOST, () -> this.openModal(1)
         )
      );
      this.addRenderableWidget(
         new FlatButton(
            ix + half,
            this.segY + 2,
            iw - half - 2,
            18,
            CREATE_TEAM,
            this.mode == 2 ? FlatButton.Style.PRIMARY : FlatButton.Style.GHOST,
            () -> this.openModal(2)
         )
      );
      int y = this.segY + 22 + 8 + hint + 10;
      this.channelY = y;
      this.channel = this.field(tr, ix, y + 12, iw, 32, this.draftChannel, CHANNEL, t -> this.draftChannel = t);
      this.channel.setY(y + 12 + 12);
      y += 12 + ih + 12;
      this.passwordY = y;
      int passW = iw - 112;
      this.password = this.field(tr, ix, y + 12, passW, 64, this.draftPassword, PASSWORD, t -> this.draftPassword = t);
      this.password.setY(y + 12 + 12);
      PasswordMask.apply(this.password, () -> !this.passwordShown);
      this.addRenderableWidget(
         new FlatButton(
            ix + passW + 4,
            y + 12,
            52,
            ih,
            Component.translatable(this.passwordShown ? "anarchiaping.settings.hide" : "anarchiaping.settings.show"),
            FlatButton.Style.SECONDARY,
            () -> {
               this.passwordShown = !this.passwordShown;
               this.rebuildWidgets();
            }
         )
      );
      this.addRenderableWidget(
         new FlatButton(
            ix + iw - 52,
            y + 12,
            52,
            ih,
            Component.translatable("anarchiaping.settings.random"),
            FlatButton.Style.SECONDARY,
            () -> this.password.setValue(Invite.randomPassword())
         )
      );
      y += 12 + ih;
      this.errY = y + 4;
      y += 16;
      this.addRenderableWidget(new FlatButton(ix, y, 64, 22, CANCEL, FlatButton.Style.GHOST, this::onClose));
      Component act = Component.translatable(this.mode == 1 ? "anarchiaping.modal.join" : "anarchiaping.modal.create");
      int aw = Math.max(72, tr.width(act) + 20);
      this.addRenderableWidget(new FlatButton(ix + iw - aw, y, aw, 22, act, FlatButton.Style.PRIMARY, this::join));
      if (this.mode == 1) {
         Component paste = Component.translatable("anarchiaping.settings.paste_invite");
         int pw = tr.width(paste) + 16;
         this.addRenderableWidget(new FlatButton(ix + iw - aw - 6 - pw, y, pw, 22, paste, FlatButton.Style.SECONDARY, this::pasteInvite));
      }
   }

   public void onClose() {
      if (this.form) {
         this.form = false;
         this.localError = null;
         this.rebuild();
      } else {
         super.onClose();
      }
   }

   private void detailPage(Settings s, Font tr) {
      Settings.Team t = s.team(this.detail);
      String ch = this.detail;
      this.detailRole = AnarchiaPing.TEAM_ROLE.get(ch);
      boolean owner = this.detailRole == Role.OWNER;
      boolean admin = owner || this.detailRole == Role.ADMIN;
      int y = this.top;
      this.addRenderableWidget(new FlatButton(this.cx, y, 52, 20, BACK, FlatButton.Style.GHOST, () -> {
         this.detail = null;
         this.confirmDelete = false;
         this.rebuild();
      }));
      int leaveW = tr.width(LEAVE) + 14;
      int inviteW = tr.width(INVITE) + 14;
      this.addRenderableWidget(new FlatButton(this.cx + this.cw - leaveW, y, leaveW, 20, LEAVE, FlatButton.Style.DANGER, () -> {
         this.localError = null;
         AnarchiaPing.removeTeam(t);
         this.detail = null;
         this.rebuild();
      }));
      this.addRenderableWidget(new FlatButton(this.cx + this.cw - leaveW - 4 - inviteW, y, inviteW, 20, INVITE, FlatButton.Style.GHOST, () -> this.copyInvite(t)));
      this.detailName = Component.literal(tr.plainSubstrByWidth(ch, this.cw - 60 - leaveW - inviteW - 8)).withStyle(ChatFormatting.BOLD);
      y += 26;
      List<String> online = AnarchiaPing.TEAM_MEMBERS.getOrDefault(ch, List.of());
      List<String> all = new ArrayList<>(online);
      Set<String> off = new HashSet<>();
      if (t.known != null) {
         for (String k : t.known) {
            if (!all.contains(k)) {
               all.add(k);
               off.add(k);
            }
         }
      }

      this.detailMembers = all;
      this.detailOffline = off;
      this.detailAdmins = AnarchiaPing.TEAM_ADMINS.getOrDefault(ch, List.of());
      this.detailOwners = AnarchiaPing.TEAM_OWNERS.getOrDefault(ch, List.of());
      this.detailAnarchia = AnarchiaPing.TEAM_ANARCHIA.getOrDefault(ch, List.of());
      int manage = admin ? 80 : 0;
      int listBottom = this.statusY - 6 - manage;
      this.listY = y;
      int rows = Math.max(1, (listBottom - y) / 20);
      int size = this.detailMembers.size();
      this.listRows = rows;
      this.listMax = Math.max(0, size - rows);
      this.listScroll = Math.min(this.listScroll, this.listMax);
      this.listShown = Math.min(rows, size);
      this.muteX = new int[this.listShown];
      this.muteHit = new FlatHit[this.listShown];

      for (int i = 0; i < this.listShown; i++) {
         String m = this.detailMembers.get(this.listScroll + i);
         if (!m.equals(this.nick)) {
            int ry = y + i * 20;
            if (this.detailOffline.contains(m)) {
               this.addRenderableWidget(new FlatButton(this.cx + this.cw - 44, ry + 2, 40, 14, FORGET, FlatButton.Style.GHOST, () -> {
                  if (t.known != null && t.known.remove(m)) {
                     AnarchiaPing.saveSettings();
                  }

                  this.rebuildWidgets();
               }));
            } else {
               int bx = this.cx + this.cw - 4;
               boolean theirAdmin = this.detailAdmins.contains(m);
               if (owner || admin && !theirAdmin) {
                  bx -= 40;
                  this.addRenderableWidget(new FlatButton(bx, ry + 2, 40, 14, KICK, FlatButton.Style.DANGER, () -> {
                     AnarchiaPing.RELAY.send(new Message.Kick(ch, m));
                     if (t.known != null && t.known.remove(m)) {
                        AnarchiaPing.saveSettings();
                     }
                  }));
                  bx -= 4;
               }

               if (owner) {
                  bx -= 44;
                  this.addRenderableWidget(
                     new FlatButton(
                        bx,
                        ry + 2,
                        44,
                        14,
                        theirAdmin ? DROP_ADMIN : MAKE_ADMIN,
                        FlatButton.Style.GHOST,
                        () -> AnarchiaPing.RELAY.send(new Message.SetRole(ch, m, theirAdmin ? Role.MEMBER : Role.ADMIN))
                     )
                  );
                  bx -= 4;
               }

               bx -= 14;
               this.muteX[i] = bx;
               this.muteHit[i] = (FlatHit)this.addRenderableWidget(new FlatHit(bx, ry + 2, 14, 14, MUTE_PLAYER, () -> this.toggleLocalMute(m)));
            }
         }
      }

      if (admin) {
         int by = listBottom + 4;
         int third = (this.cw - 8) / 3;
         if (owner) {
            Integer l = AnarchiaPing.TEAM_LIMIT.get(ch);
            int limit = l == null ? 32 : l;
            this.addRenderableWidget(
               new FlatButton(
                  this.cx,
                  by,
                  third,
                  20,
                  Component.translatable("anarchiaping.team.limit", new Object[]{limit}),
                  false,
                  () -> AnarchiaPing.RELAY.send(new Message.ChannelOptions(ch, nextLimit(limit)))
               )
            );
            this.addRenderableWidget(
               new FlatButton(
                  this.cx + 2 * (third + 4),
                  by,
                  this.cw - 2 * (third + 4),
                  20,
                  Component.translatable(this.confirmDelete ? "anarchiaping.team.delete_confirm" : "anarchiaping.team.delete"),
                  FlatButton.Style.DANGER,
                  () -> {
                     if (this.confirmDelete) {
                        AnarchiaPing.RELAY.send(new Message.DeleteChannel(ch));
                        this.detail = null;
                     }

                     this.confirmDelete = !this.confirmDelete;
                     this.rebuild();
                  }
               )
            );
         }

         this.addRenderableWidget(
            new FlatButton(
               this.cx + third + 4,
               by,
               third,
               20,
               Component.translatable("anarchiaping.team.log_refresh"),
               false,
               () -> AnarchiaPing.RELAY.send(new Message.LogRequest(ch))
            )
         );
         this.logY = by + 20 + 4;
         if (!ch.equals(this.loggedFor)) {
            this.loggedFor = ch;
            AnarchiaPing.RELAY.send(new Message.LogRequest(ch));
         }
      }
   }

   private static int nextLimit(int current) {
      for (int l : LIMITS) {
         if (l > current) {
            return l;
         }
      }

      return LIMITS[0];
   }

   private void markersPage(Settings s) {
      int y = this.top;
      if (this.preview) {
         this.previewY = y;
         y += 68;
      }

      int x = this.cx + 1;
      int w = this.cw - 2;
      int ry = this.section(y, "anarchiaping.settings.section.look", 6);
      this.addRenderableWidget(new FlatSlider(x, ry, w, 24, Component.translatable("anarchiaping.settings.size_name"), (s.markerScale - 0.6F) / 1.4F, v -> {
         float f = 0.6F + (float)v * 1.4F;
         s.markerScale = Math.round(f * 20.0F) / 20.0F;
      }, () -> Component.literal(Math.round(s.markerScale * 100.0F) + "%")));
      ry += 24;
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.nick"), s.showNick, on -> s.showNick = on));
      ry += 24;
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.distance"), s.showDistance, on -> s.showDistance = on));
      ry += 24;
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.lobby"), s.showLobby, on -> s.showLobby = on));
      ry += 24;
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.age"), s.showAge, on -> s.showAge = on));
      ry += 24;
      this.colorSection = this.secCount - 1;
      this.colorPicker = (FlatColorPicker)this.addRenderableWidget(
         new FlatColorPicker(x, ry, w, 24, Component.translatable("anarchiaping.settings.color_name"), s.playerColor, PingHud.playerColor(this.nick), c -> {
            s.playerColor = c;
            AnarchiaPing.PINGS.setColor(c);
         })
      );
      this.colorPicker.setBottomLimit(this.bottom);
      List<GuiEventListener> kids = this.children();
      kids.remove(this.colorPicker);
      kids.add(0, this.colorPicker);
   }

   private void visibilityPage(Settings s) {
      int x = this.cx + 1;
      int w = this.cw - 2;
      int lifeSpan = 57;
      int ry = this.section(this.top, "anarchiaping.settings.section.lifetime", 2);
      this.addRenderableWidget(
         new FlatButton(
            x,
            ry,
            w,
            24,
            Component.translatable("anarchiaping.settings.default_mode", new Object[]{Component.translatable("anarchiaping.mode." + s.defaultMode)}),
            FlatButton.Style.GHOST,
            () -> {
               PingMode[] all = PingMode.values();
               PingMode next = all[(AnarchiaPing.defaultMode().ordinal() + 1) % all.length];
               s.defaultMode = next.wire();
               this.rebuildWidgets();
            }
         )
      );
      ry += 24;
      this.addRenderableWidget(
         new FlatSlider(
            x,
            ry,
            w,
            24,
            Component.translatable("anarchiaping.settings.timed_name"),
            (double)(s.timedSeconds - 3) / lifeSpan,
            v -> s.timedSeconds = 3 + (int)Math.round(v * lifeSpan),
            () -> Component.translatable("anarchiaping.unit.seconds", new Object[]{s.timedSeconds})
         )
      );
      ry += 24;
      ry = this.section(ry + 1 + 12, "anarchiaping.settings.section.range", 2);
      this.addRenderableWidget(
         new FlatSlider(
            x,
            ry,
            w,
            24,
            Component.translatable("anarchiaping.settings.range_name"),
            s.maxDistance / 2000.0,
            v -> s.maxDistance = (int)Math.round(v * 2000.0 / 50.0) * 50,
            () -> s.maxDistance == 0
               ? Component.translatable("anarchiaping.settings.range_off_value")
               : Component.translatable("anarchiaping.unit.meters", new Object[]{s.maxDistance})
         )
      );
      ry += 24;
      this.addRenderableWidget(
         new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.crosshair"), s.fadeNearCrosshair, on -> s.fadeNearCrosshair = on)
      );
   }

   private void notificationsPage(Settings s) {
      int x = this.cx + 1;
      int w = this.cw - 2;
      int ry = this.section(this.top, "anarchiaping.settings.section.sound", 2);
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.sound"), s.teamSound, on -> s.teamSound = on));
      ry += 24;
      this.addRenderableWidget(
         new FlatSlider(
            x,
            ry,
            w,
            24,
            Component.translatable("anarchiaping.settings.volume_name"),
            s.soundVolume,
            v -> s.soundVolume = (float)Math.round(v * 20.0) / 20.0F,
            () -> Component.literal(Math.round(s.soundVolume * 100.0F) + "%")
         )
      );
      ry += 24;
      ry = this.section(ry + 1 + 12, "anarchiaping.settings.section.messages", 2);
      this.addRenderableWidget(new FlatToggle(x, ry, w, 24, Component.translatable("anarchiaping.settings.ping_messages"), s.pingMessages, on -> s.pingMessages = on));
      ry += 24;
      this.addRenderableWidget(
         new FlatButton(
            x,
            ry,
            w,
            24,
            Component.translatable(
               "anarchiaping.settings.feed_corner", new Object[]{Component.translatable("anarchiaping.corner." + Math.floorMod(s.feedCorner, 4))}
            ),
            FlatButton.Style.GHOST,
            () -> {
               s.feedCorner = Math.floorMod(s.feedCorner + 1, 4);
               this.rebuildWidgets();
            }
         )
      );
   }

   private void keysPage(Font tr) {
      KeyMapping[] keys = AnarchiaPing.keyBindings();
      this.keyNames = new Component[keys.length];
      this.keyBound = new Component[keys.length];
      this.keyBoundW = new int[keys.length];

      for (int i = 0; i < keys.length; i++) {
         this.keyNames[i] = Component.translatable(AnarchiaPing.KEY_NAMES[i]);
         this.keyBound[i] = keys[i].getTranslatedKeyMessage();
         this.keyBoundW[i] = tr.width(this.keyBound[i]);
      }

      this.keysHint = tr.split(Component.translatable("anarchiaping.settings.keys_hint"), this.cw);
      this.addRenderableWidget(
         new FlatButton(
            this.cx, this.top, this.cw, 24, Component.translatable("anarchiaping.settings.open_controls"), FlatButton.Style.SECONDARY, this::openControls
         )
      );
      this.keysY = this.section(this.top + 24 + 12, null, keys.length);

      for (int i = 0; i < keys.length; i++) {
         this.addRenderableWidget(
            new FlatButton(this.cx + 1, this.keysY + i * 24, this.cw - 2, 24, Component.empty(), FlatButton.Style.GHOST, this::openControls)
         );
      }
   }

   private int section(int y, String key, int rows) {
      this.secY[this.secCount] = y;
      this.secLabel[this.secCount] = key == null ? null : Component.translatable(key);
      this.secChars[this.secCount] = key == null ? null : Flat.chars(this.secLabel[this.secCount].getString());
      this.secRows[this.secCount] = rows;
      this.secCount++;
      return y + (key == null ? 0 : 13) + 1;
   }

   private void openControls() {
      Minecraft mc = Minecraft.getInstance();
      mc.setScreen(new KeyBindsScreen(this, mc.options));
   }

   private void toggleMute(Settings.Team t) {
      if (t.muted && enabledTeams() >= 4) {
         this.localError = Component.translatable("anarchiaping.error.too_many_channels");
         this.dirty = true;
      } else {
         this.localError = null;
         AnarchiaPing.setMuted(t, !t.muted, this.nick);
         this.rebuild();
      }
   }

   private void toggleLocalMute(String member) {
      List<String> muted = AnarchiaPing.SETTINGS.mutedPlayers;
      if (!muted.remove(member)) {
         muted.add(member);
      }

      AnarchiaPing.saveSettings();
      this.rebuild();
   }

   private static int enabledTeams() {
      int n = 0;

      for (Settings.Team t : AnarchiaPing.SETTINGS.teams) {
         if (!t.muted) {
            n++;
         }
      }

      return n;
   }

   private static int teamsSig() {
      Settings s = AnarchiaPing.SETTINGS;
      int sig = s.mutedPlayers.size();

      for (int i = 0; i < s.teams.size(); i++) {
         String c = s.teams.get(i).channel;
         sig = sig * 31 + System.identityHashCode(AnarchiaPing.TEAM_MEMBERS.get(c));
         sig = sig * 31 + System.identityHashCode(AnarchiaPing.TEAM_ADMINS.get(c));
         sig = sig * 31 + Objects.hashCode(AnarchiaPing.TEAM_ROLE.get(c));
         sig = sig * 31 + Objects.hashCode(AnarchiaPing.TEAM_LIMIT.get(c));
      }

      return sig;
   }

   private void rebuild() {
      this.dirty = true;
      this.rebuildWidgets();
   }

   private EditBox field(Font tr, int x, int boxY, int boxW, int maxLength, String value, Component name, Consumer<String> onChange) {
      EditBox f = new EditBox(tr, x + 6, boxY + 6, boxW - 12, 12, name);
      f.setMaxLength(maxLength);
      f.setValue(value);
      f.setResponder(onChange);
      f.setBordered(false);
      return (EditBox)this.addRenderableWidget(f);
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
      if (this.category == SettingsScreen.Category.TEAMS && !this.form && this.detail != null && this.listMax > 0) {
         int next = Math.clamp(this.listScroll - (long)Math.signum(verticalAmount), 0, this.listMax);
         if (next != this.listScroll) {
            this.listScroll = next;
            this.rebuild();
         }

         return true;
      } else {
         return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
      }
   }

   public boolean isPauseScreen() {
      return false;
   }

   public void removed() {
      AnarchiaPing.saveSettings();
   }

   @Override
   public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      Gfx.fill(context, 0, 0, this.width, this.height, -1710882289);
      if (this.form) {
         Flat.shadow(context, this.formX, this.formY, this.formW, this.formH, 6);
         Flat.outlined(context, this.formX, this.formY, this.formW, this.formH, 6, 385875967, 1353157626);
         Flat.outlined(context, this.formX + 12, this.segY, this.formW - 24, 22, 5, -2147023854, 956301311);
         if (this.channel != null) {
            inputTall(context, this.channel.getX() - 6, this.channel.getY() - 12, this.channel.getWidth() + 12, this.channel.isFocused());
            inputTall(
               context, this.password.getX() - 6, this.password.getY() - 12, this.password.getWidth() + 12, this.password.isFocused()
            );
         }
      } else {
         Flat.shadow(context, this.winX, this.winY, this.winW, this.winH, 6);
         Flat.round(context, this.winX, this.winY, this.winW, this.winH, 6, -804124122);
         Flat.roundLeft(context, this.winX + 1, this.winY + 1, this.navW - 1, this.winH - 2, 5, -1341454824);
         Flat.ring(context, this.winX, this.winY, this.winW, this.winH, 6, -1868067846);
         Flat.gloss(context, this.winX, this.winY, this.winW, this.winH, 6);
         Gfx.fill(context, this.winX + this.navW, this.winY + 1, this.winX + this.navW + 1, this.winY + this.winH - 1, 1353157626);
         Gfx.fill(context, this.winX + 1, this.winY + 32, this.winX + this.winW - 1, this.winY + 32 + 1, 1353157626);
         if (this.category == SettingsScreen.Category.MARKERS && this.preview) {
            Flat.card(context, this.cx, this.previewY, this.cw, 56, false);
         }

         for (int i = 0; i < this.secCount; i++) {
            int sy = this.secY[i] + (this.secLabel[i] == null ? 0 : 13);
            int extra = i == this.colorSection && this.colorPicker != null ? this.colorPicker.getHeight() - 24 : 0;
            Flat.card(context, this.cx, sy, this.cw, this.secRows[i] * 24 + 2 + extra, false);
         }

         if (this.category == SettingsScreen.Category.TEAMS && this.emptyY >= 0 && !this.form && this.detail == null) {
            Flat.round(context, this.cx, this.emptyY, this.cw, 120, 6, Flat.alpha(385875967, 128));
            Flat.dashed(context, this.cx, this.emptyY, this.cw, 120, 956301311);
         }

         for (int i = 0; i < this.tileCount; i++) {
            Flat.card(context, this.tileX[i], this.tileY[i], this.tileW, this.tileH, this.tileHit[i] != null && this.tileHit[i].hot());
         }

         for (int i = 0; i < this.listShown; i++) {
            Flat.round(context, this.cx, this.listY + i * 20, this.cw, 18, 2, 385875967);
         }
      }
   }

   private static void inputTall(GuiGraphicsExtractor ctx, int x, int y, int w, boolean focused) {
      Flat.outlined(ctx, x, y, w, 32, 4, -2147023854, focused ? -7643914 : 956301311);
   }

   private static void input(GuiGraphicsExtractor ctx, int x, int y, int w, boolean focused) {
      Flat.round(ctx, x, y, w, 20, 2, -2147023854);
      Flat.border(ctx, x, y, w, 20, focused ? -7643914 : 822083583);
   }

   @Override
   public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
      if (this.category == SettingsScreen.Category.TEAMS && !this.form && teamsSig() != this.shownSig) {
         this.rebuildWidgets();
      }

      super.extractRenderState(context, mouseX, mouseY, delta);
      Font tr = Minecraft.getInstance().font;
      this.signature(context, tr);
      this.refreshStatus(tr);
      if (this.form) {
         this.modal(context, tr);
         this.updateBox(context, tr);
      } else {
         Icons.draw(context, Icons.Kind.MARKERS, this.winX + 12, this.winY + 12, -7643914);
         Gfx.text(context, tr, BRAND, this.winX + 12 + 12, this.winY + 12, -460036, false);
         int spx = this.winX + 8;
         int spw = this.navW - 16;
         int spy = this.winY + this.winH - 8 - 20;
         Flat.outlined(context, spx, spy, spw, 20, 4, 553648127, 822083583);
         PlayerInfo self = PingHud.entryFor(this.nick);
         int selfColor = 0xFF000000 | PingHud.ownColor(this.nick);
         if (self != null) {
            PingHud.head(context, self, spx + 7, spy + 6, selfColor);
         } else {
            Flat.round(context, spx + 6, spy + 5, 10, 10, 2, Flat.alpha(selfColor, 136));
         }

         Gfx.text(context, tr, tr.plainSubstrByWidth(this.nick, spw - 26), spx + 20, spy + 3, -460036, false);
         TextScale.push(context, spx + 20, spy + 12, 0.5F);
         Gfx.text(context, tr, this.stateText, 0, 0, this.stateColor, false);
         TextScale.pop(context);
         Gfx.text(context, tr, this.category.label, this.cx, this.winY + 12, -460036, false);
         int right = this.cx + this.cw;
         if (this.plusHit != null) {
            int bx = this.plusHit.getX();
            int by = this.plusHit.getY();
            Flat.outlined(context, bx, by, 20, 20, 4, this.plusHit.hot() ? 780885238 : 385875967, this.plusHit.hot() ? -1869914890 : 956301311);
            Icons.draw(context, Icons.Kind.PLUS, bx + 6, by + 6, -460036);
            right = bx - 6;
         }

         if (AnarchiaPing.lobby != null) {
            String own = Lobby.label(AnarchiaPing.lobby);
            int pw = tr.width(own) + 18;
            int px = right - pw;
            int py = this.winY + 12 - 3;
            Flat.pill(context, px, py, pw, 14, Flat.alpha(-15681151, 34));
            Flat.round(context, px + 5, py + 5, 4, 4, 2, -15681151);
            Gfx.text(context, tr, own, px + 12, py + 3, -15681151, false);
         }

         switch (this.category) {
            case TEAMS:
               if (this.detail != null) {
                  this.details(context, tr);
               } else {
                  this.grid(context, tr);
               }
               break;
            case MARKERS:
               if (this.preview) {
                  this.preview(context, tr);
               }
            case VISIBILITY:
            case NOTIFICATIONS:
            default:
               break;
            case KEYS:
               this.keys(context, tr);
         }

         for (int i = 0; i < this.secCount; i++) {
            int sy = this.secY[i];
            if (this.secLabel[i] != null) {
               Flat.microLabel(context, tr, this.secChars[i], this.cx + 4, sy, -3883290);
               sy += 13;
            }

            for (int k = 1; k < this.secRows[i]; k++) {
               Gfx.fill(context, this.cx + 12, sy + k * 24, this.cx + this.cw - 12, sy + k * 24 + 1, 1353157626);
            }
         }

         this.toast(context, tr);
         this.updateBox(context, tr);
      }
   }

   private void signature(GuiGraphicsExtractor ctx, Font tr) {
      String s = "made by OrzełWTF";
      float scale = 0.85F;
      int w = Math.round(tr.width(s) * scale);
      int x = this.width - w - 8;
      int y = this.height - 14;

      for (int dx = -1; dx <= 1; dx++) {
         for (int dy = -1; dy <= 1; dy++) {
            if (dx != 0 || dy != 0) {
               TextScale.push(ctx, x + dx, y + dy, scale);
               Gfx.text(ctx, tr, s, 0, 0, 1353209335, false);
               TextScale.pop(ctx);
            }
         }
      }

      TextScale.push(ctx, x, y, scale);
      Gfx.text(ctx, tr, s, 0, 0, -2575106, false);
      TextScale.pop(ctx);
   }

   private void toast(GuiGraphicsExtractor ctx, Font tr) {
      if (this.toastAt != 0L && !this.statusLines.isEmpty()) {
         long age = System.currentTimeMillis() - this.toastAt;
         if (age > 3300L) {
            this.toastAt = 0L;
         } else {
            int a = age < 3000L ? 255 : Math.max(8, (int)(255L * (3300L - age) / 300L));
            FormattedCharSequence line = this.statusLines.get(0);
            int w = tr.width(line) + 24;
            int x = this.cx + (this.cw - w) / 2;
            int y = this.winY + this.winH - 12 - 18;
            Flat.round(ctx, x, y, w, 18, 4, Flat.alpha(553648127, a));
            Flat.ring(ctx, x, y, w, 18, 4, Flat.alpha(-770210, a));
            Flat.round(ctx, x + 8, y + 7, 4, 4, 2, Flat.alpha(-770210, a));
            Gfx.text(ctx, tr, line, x + 16, y + 5, Flat.alpha(-460036, a), false);
         }
      }
   }

   private void modal(GuiGraphicsExtractor ctx, Font tr) {
      int ix = this.formX + 12;
      int hy = this.segY + 22 + 8;

      for (int i = 0; i < this.formHint.size() && i < 2; i++) {
         Gfx.text(ctx, tr, this.formHint.get(i), ix, hy + i * 10, -3883290, false);
      }

      Gfx.text(ctx, tr, CHANNEL, ix, this.channelY, -3883290, false);
      Gfx.text(ctx, tr, PASSWORD, ix, this.passwordY, -3883290, false);
      if (this.localError != this.shownErr) {
         this.shownErr = this.localError;
         this.errLine = this.localError == null ? null : (FormattedCharSequence)tr.split(this.localError, this.formW - 24 - 10).get(0);
      }

      if (this.errLine != null) {
         Flat.round(ctx, ix, this.errY + 1, 6, 6, 3, -770210);
         Gfx.text(ctx, tr, this.errLine, ix + 10, this.errY, -770210, false);
      }
   }

   private void grid(GuiGraphicsExtractor ctx, Font tr) {
      if (this.emptyY >= 0) {
         int mx = this.cx + this.cw / 2;
         Flat.outlined(ctx, mx - 12, this.emptyY + 16, 24, 24, 6, 780885238, -1869914890);
         Icons.draw(ctx, Icons.Kind.TEAMS, mx - 4, this.emptyY + 24, -3883290);
         Gfx.text(ctx, tr, TEAMS_NONE, mx - tr.width(TEAMS_NONE) / 2, this.emptyY + 48, -460036, false);
         Gfx.text(ctx, tr, EMPTY_HINT, mx - tr.width(EMPTY_HINT) / 2, this.emptyY + 60, -3883290, false);
      }

      for (int i = 0; i < this.tileCount; i++) {
         int tx = this.tileX[i];
         int ty = this.tileY[i];
         Gfx.text(ctx, tr, this.tileName.get(i), tx + 8, ty + 8, -460036, false);
         roleIcon(ctx, this.tileRole.get(i), tx + 8 + this.tileNameW[i] + 5, ty + 8);
         int iy = ty + this.tileH - 8 - 16;
         boolean leaving = this.tileLeave[i];
         if (this.tileBadge[i]) {
            Flat.outlined(ctx, tx + 8, iy + 2, this.tileInfoW[i] + 12, 12, 6, -2147023854, 956301311);
            Gfx.text(ctx, tr, this.tileInfo.get(i), tx + 14, iy + 4, -3883290, false);
         } else {
            Gfx.text(ctx, tr, this.tileInfo.get(i), tx + 8, iy + 4, leaving ? -770210 : -7436112, false);
         }

         FlatHit lh = this.leaveHit[i];
         Icons.draw(ctx, Icons.Kind.LEAVE, lh.getX() + 4, lh.getY() + 4, !lh.hot() && !leaving ? -3883290 : -770210);
         this.heads(ctx, tr, this.tileMembers.get(i), this.tileMore.get(i), this.tileHeadsX[i], ty + 8);
      }
   }

   private void heads(GuiGraphicsExtractor ctx, Font tr, List<String> members, Component more, int x, int y) {
      ClientPacketListener net = Minecraft.getInstance().getConnection();
      int shown = Math.min(4, members.size());

      for (int j = 0; j < shown; j++) {
         String m = members.get(j);
         int color = 0xFF000000 | PingHud.memberColor(m, this.nick);
         PlayerInfo entry = net == null ? null : PingHud.entryFor(m);
         int hx = x + j * 12;
         if (entry != null) {
            PingHud.head(ctx, entry, hx, y, color);
         } else {
            Flat.round(ctx, hx - 1, y - 1, 10, 10, 2, Flat.alpha(color, 136));
         }
      }

      if (more != null) {
         Gfx.text(ctx, tr, more, x + shown * 12 + 2, y, -3883290, false);
      }
   }

   private static void roleIcon(GuiGraphicsExtractor ctx, Role role, int x, int y) {
      if (role == Role.OWNER) {
         int c = -680437;
         Gfx.fill(ctx, x, y + 5, x + 9, y + 8, c);
         Gfx.fill(ctx, x, y + 1, x + 1, y + 5, c);
         Gfx.fill(ctx, x + 4, y, x + 5, y + 5, c);
         Gfx.fill(ctx, x + 8, y + 1, x + 9, y + 5, c);
         Gfx.fill(ctx, x + 1, y + 3, x + 3, y + 5, c);
         Gfx.fill(ctx, x + 6, y + 3, x + 8, y + 5, c);
      } else if (role == Role.ADMIN) {
         int c = -7643914;
         Gfx.fill(ctx, x + 1, y, x + 8, y + 4, c);
         Gfx.fill(ctx, x + 2, y + 4, x + 7, y + 6, c);
         Gfx.fill(ctx, x + 3, y + 6, x + 6, y + 7, c);
         Gfx.fill(ctx, x + 4, y + 7, x + 5, y + 8, c);
      }
   }

   private void details(GuiGraphicsExtractor ctx, Font tr) {
      Gfx.text(ctx, tr, this.detailName, this.cx + 60, this.top + 6, -460036, false);
      if (this.detailMembers.isEmpty()) {
         Gfx.text(ctx, tr, TEAM_EMPTY, this.cx + 4, this.listY + 4, -3883290, false);
      }

      ClientPacketListener net = Minecraft.getInstance().getConnection();
      List<String> muted = AnarchiaPing.SETTINGS.mutedPlayers;
      Component hint = null;
      int hintX = 0;
      int hintY = 0;

      for (int i = 0; i < this.listShown; i++) {
         String m = this.detailMembers.get(this.listScroll + i);
         int ry = this.listY + i * 20;
         int color = 0xFF000000 | PingHud.memberColor(m, this.nick);
         boolean me = m.equals(this.nick);
         Gfx.fill(ctx, this.cx, ry + 3, this.cx + 2, ry + 18 - 3, color);
         PlayerInfo entry = net == null ? null : net.getPlayerInfo(m);
         if (entry != null) {
            PingHud.head(ctx, entry, this.cx + 8, ry + 5, color);
         } else if (!PingHud.headByName(ctx, m, this.cx + 8, ry + 5, color)) {
            Flat.round(ctx, this.cx + 7, ry + 4, 10, 10, 2, Flat.alpha(color, 136));
         }

         boolean offline = this.detailOffline.contains(m);
         boolean away = !offline && net != null && entry == null && !me;
         boolean localMuted = muted.contains(m);
         int x = this.cx + 22;
         Gfx.text(ctx, tr, m, x, ry + 5, me ? -7643914 : (!offline && !away && !localMuted ? -460036 : -3883290), false);
         x += tr.width(m) + 4;
         boolean ownerTag = me ? this.detailRole == Role.OWNER : this.detailOwners.contains(m);
         Component tag = ownerTag ? OWNER_TAG : (this.detailAdmins.contains(m) ? ADMIN_TAG : null);
         if (tag != null) {
            int tc = ownerTag ? -680437 : -7643914;
            int w = tr.width(tag) + 6;
            Flat.pill(ctx, x, ry + 4, w, 10, Flat.alpha(tc, 51));
            Gfx.text(ctx, tr, tag, x + 3, ry + 5, tc, false);
         }

         int right = !me && this.muteHit[i] != null ? this.muteX[i] - 4 : this.cx + this.cw - 6;
         String lob = offline ? null : (me ? AnarchiaPing.lobby : AnarchiaPing.MEMBER_LOBBY.get(m));
         if (lob != null) {
            String l = Lobby.label(lob);
            int w = tr.width(l) + 6;
            int lc = lob.equals(AnarchiaPing.lobby) ? -15681151 : -7643914;
            Flat.pill(ctx, right - w, ry + 4, w, 10, Flat.alpha(lc, 51));
            Gfx.text(ctx, tr, l, right - w + 3, ry + 5, lc, false);
         } else if (offline) {
            Gfx.text(ctx, tr, OFFLINE, right - 44 - tr.width(OFFLINE), ry + 5, -3883290, false);
         } else if (away) {
            Component off = AnarchiaPing.onAnarchia && this.detailAnarchia.contains(m) ? OFF_ANARCHIA : OFF_SERVER;
            Gfx.text(ctx, tr, off, right - tr.width(off), ry + 5, -3883290, false);
         }

         if (this.muteHit[i] != null) {
            speaker(ctx, this.muteX[i], ry + 2, localMuted, this.muteHit[i].hot());
            if (this.muteHit[i].isHovered()) {
               hint = localMuted ? UNMUTE_PLAYER : MUTE_PLAYER;
               hintX = this.muteX[i];
               hintY = ry + 2;
            }
         }
      }

      if (this.listMax > 0) {
         int trackH = this.listRows * 20 - 2;
         int thumbH = Math.max(8, trackH * this.listRows / (this.listRows + this.listMax));
         int thumbY = this.listY + (trackH - thumbH) * this.listScroll / this.listMax;
         Gfx.fill(ctx, this.cx + this.cw + 4, this.listY, this.cx + this.cw + 6, this.listY + trackH, 385875967);
         Gfx.fill(ctx, this.cx + this.cw + 4, thumbY, this.cx + this.cw + 6, thumbY + thumbH, -3883290);
      }

      if (hint != null) {
         int w = tr.width(hint) + 8;
         int xx = Math.min(hintX, this.cx + this.cw - w);
         Flat.round(ctx, xx, hintY - 14, w, 12, 2, 1353157626);
         Gfx.text(ctx, tr, hint, xx + 4, hintY - 12, -460036, false);
      }

      if (this.logY >= 0) {
         this.refreshLog();
         Gfx.text(ctx, tr, LOG, this.cx, this.logY, -3883290, false);
         if (this.logLines.isEmpty()) {
            Gfx.text(ctx, tr, LOG_EMPTY, this.cx, this.logY + 12, -7436112, false);
         }

         for (int i = 0; i < this.logLines.size(); i++) {
            Gfx.text(ctx, tr, this.logLines.get(i), this.cx, this.logY + 12 + i * 10, -460036, false);
         }
      }
   }

   private static void speaker(GuiGraphicsExtractor ctx, int x, int y, boolean muted, boolean hot) {
      if (hot) {
         Flat.round(ctx, x, y, 14, 14, 3, 780885238);
      }

      int c = muted ? -3883290 : -460036;
      Gfx.fill(ctx, x + 2, y + 5, x + 4, y + 9, c);
      Gfx.fill(ctx, x + 4, y + 4, x + 5, y + 10, c);
      Gfx.fill(ctx, x + 5, y + 3, x + 6, y + 11, c);
      if (muted) {
         for (int k = 0; k < 4; k++) {
            Gfx.fill(ctx, x + 8 + k, y + 5 + k, x + 9 + k, y + 6 + k, -7643914);
            Gfx.fill(ctx, x + 11 - k, y + 5 + k, x + 12 - k, y + 6 + k, -7643914);
         }
      } else {
         Gfx.fill(ctx, x + 8, y + 6, x + 9, y + 8, c);
         Gfx.fill(ctx, x + 10, y + 4, x + 11, y + 10, c);
      }
   }

   private void refreshLog() {
      List<Message.LogEntry> l = AnarchiaPing.TEAM_LOG.get(this.detail);
      if (l != this.shownLog) {
         this.shownLog = l;
         List<Component> out = new ArrayList<>();

         for (int i = l == null ? -1 : l.size() - 1; i >= 0 && out.size() < 4; i--) {
            Message.LogEntry e = l.get(i);
            out.add(
               Component.translatable(
                  e.placed() ? "anarchiaping.team.log_placed" : "anarchiaping.team.log_removed",
                  new Object[]{TIME.format(Instant.ofEpochMilli(e.at())), e.nick()}
               )
            );
         }

         this.logLines = out;
      }
   }

   private void status(GuiGraphicsExtractor ctx, Font tr) {
      for (int i = 0; i < this.statusLines.size() && i < 2; i++) {
         Gfx.text(ctx, tr, this.statusLines.get(i), this.statusX, this.statusY + i * 10, this.statusColor, false);
      }
   }

   private void keys(GuiGraphicsExtractor ctx, Font tr) {
      for (int i = 0; i < this.keyNames.length; i++) {
         int ry = this.keysY + i * 24;
         int w = this.keyBoundW[i] + 10;
         Gfx.text(ctx, tr, this.keyNames[i], this.cx + 8, ry + 8, -460036, false);
         Flat.round(ctx, this.cx + this.cw - 8 - w, ry + 5, w, 14, 2, -2147023854);
         Gfx.text(ctx, tr, this.keyBound[i], this.cx + this.cw - 8 - w + 5, ry + 8, -3883290, false);
      }

      int hy = this.keysY + this.keyNames.length * 24 + 1 + 8;

      for (int i = 0; i < this.keysHint.size(); i++) {
         Gfx.text(ctx, tr, this.keysHint.get(i), this.cx, hy + i * 10, -3883290, false);
      }
   }

   private void preview(GuiGraphicsExtractor ctx, Font tr) {
      Message.Ping sample = new Message.Ping(
         0,
         PingType.HERE,
         "minecraft:overworld",
         0.0,
         0.0,
         0.0,
         -1,
         this.nick,
         AnarchiaPing.lobby,
         PingHud.ownColor(this.nick),
         AnarchiaPing.SETTINGS.activeTeam
      );
      PingHud.sample(ctx, tr, sample, "84m", "12s", this.cx + this.cw / 2, this.previewY + 4 + PingHud.markerSize());
   }

   private void updateBox(GuiGraphicsExtractor ctx, Font tr) {
      String upd = UpdateCheck.newer();
      if (upd != null) {
         if (!upd.equals(this.shownUpdate)) {
            this.shownUpdate = upd;
            this.updateText = Component.translatable("anarchiaping.update", new Object[]{upd, AnarchiaPing.version});
         }

         int w = tr.width(this.updateText) + 12;
         int y = this.height - 26;
         Flat.round(ctx, 8, y, w, 22, 3, 385875967);
         Gfx.fill(ctx, 8, y + 3, 10, y + 20 - 1, -7643914);
         Gfx.text(ctx, tr, this.updateText, 14, y + 5, -460036, false);
      }
   }

   private void refreshStatus(Font tr) {
      RelayClient relay = AnarchiaPing.RELAY;
      ConnectionState st = relay.state();
      long retry = relay.retryInSeconds();
      ErrorCode err = relay.lastError();
      List<String> members = AnarchiaPing.members;
      if (this.dirty || st != this.shownState || retry != this.shownRetry || err != this.shownError || members != this.shownMembers) {
         this.dirty = false;
         this.shownState = st;
         this.shownRetry = retry;
         this.shownError = err;
         this.shownMembers = members;
         Component text;
         switch (st) {
            case CONNECTED:
               text = (Component)(this.localError != null
                  ? this.localError
                  : Component.translatable("anarchiaping.status.connected", new Object[]{members.size()}));
               this.statusColor = this.localError != null ? -770210 : -15681151;
               this.stateText = STATE_ON;
               this.stateColor = -15681151;
               break;
            case CONNECTING:
               text = retry > 0L
                  ? Component.translatable("anarchiaping.status.retry", new Object[]{retry})
                  : Component.translatable("anarchiaping.status.connecting");
               this.statusColor = -680437;
               this.stateText = STATE_WAIT;
               this.stateColor = -680437;
               break;
            default:
               text = (Component)(this.localError != null
                  ? this.localError
                  : (err != null ? Component.translatable("anarchiaping.error." + err.wire()) : Component.translatable("anarchiaping.status.disconnected")));
               this.statusColor = this.localError == null && err == null ? -3883290 : -770210;
               this.stateText = STATE_OFF;
               this.stateColor = -770210;
         }

         this.statusLines = tr.split(text, this.statusW);
         if (this.statusColor != -770210) {
            this.toastText = null;
         } else if (!this.form && !text.equals(this.toastText)) {
            this.toastText = text;
            this.toastAt = System.currentTimeMillis();
         }
      }
   }

   private void join() {
      Settings s = AnarchiaPing.SETTINGS;
      String ch = Protocol.cleanChannel(this.draftChannel);
      this.dirty = true;
      if (ch.isEmpty() && this.draftPassword.isEmpty() && !s.teams.isEmpty()) {
         this.localError = null;
         AnarchiaPing.joinTeams(this.nick);
         this.form = false;
         this.rebuild();
      } else {
         this.draftChannel = ch;
         if (!ch.isEmpty() && !this.draftPassword.isEmpty()) {
            Settings.Team t = s.team(ch);
            if (t == null) {
               if (s.teams.size() >= 4) {
                  this.localError = Component.translatable("anarchiaping.settings.too_many_teams", new Object[]{4});
                  this.rebuild();
                  return;
               }

               t = new Settings.Team(ch, this.draftPassword);
               t.muted = true;
               t.ownerToken = Settings.newToken();
               s.teams.add(t);
            } else {
               t.password = this.draftPassword;
            }

            if (t.muted && enabledTeams() >= 4) {
               this.localError = Component.translatable("anarchiaping.error.too_many_channels");
               AnarchiaPing.saveSettings();
               this.rebuild();
            } else {
               this.localError = null;
               if (t.muted) {
                  AnarchiaPing.setMuted(t, false, this.nick);
               } else {
                  AnarchiaPing.RELAY.join(ch, t.password, this.nick, t.token());
               }

               AnarchiaPing.setActiveTeam(ch);
               this.form = false;
               this.draftChannel = "";
               this.draftPassword = "";
               this.rebuild();
            }
         } else {
            this.localError = Component.translatable("anarchiaping.settings.need_channel");
            this.rebuild();
         }
      }
   }

   private void copyInvite(Settings.Team t) {
      this.dirty = true;
      if (t != null && !t.password.isEmpty()) {
         this.localError = null;
         Minecraft.getInstance().keyboardHandler.setClipboard(Invite.encode(t.channel, t.password));
      } else {
         this.localError = Component.translatable("anarchiaping.settings.need_channel");
      }
   }

   private void pasteInvite() {
      Invite.Code c = Invite.parse(Minecraft.getInstance().keyboardHandler.getClipboard());
      this.dirty = true;
      if (c == null) {
         this.localError = Component.translatable("anarchiaping.settings.bad_invite");
      } else {
         this.localError = null;
         this.channel.setValue(c.channel());
         this.password.setValue(c.password());
      }
   }

   private static enum Category {
      TEAMS("anarchiaping.settings.teams"),
      MARKERS("anarchiaping.settings.markers"),
      VISIBILITY("anarchiaping.settings.visibility"),
      NOTIFICATIONS("anarchiaping.settings.notifications"),
      KEYS("anarchiaping.settings.keys");

      final Component label;

      private Category(String key) {
         this.label = Component.translatable(key);
      }
   }
}
