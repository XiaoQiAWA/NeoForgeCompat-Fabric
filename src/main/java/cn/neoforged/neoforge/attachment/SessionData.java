package cn.neoforged.neoforge.attachment;

/// A SessionData is a "special" attachment holder that lives for the lifetime of a game session.
///
/// It allows you to manage data that is scoped to the session (rather than a particular Level), on both the client and the server.
///
/// Both synchronized and persistent attachments are supported.
public abstract class SessionData extends AttachmentHolder {
    protected SessionData() {}
}