package edu.kit.kastel;

import edu.kit.kastel.model.AccountType;
import edu.kit.kastel.model.Network;
import edu.kit.kastel.model.Post;
import edu.kit.kastel.model.User;

public class KITogram {
    private static final String MSG_OK = "OK";

    private static final String ERRMSG_MISSING_USERNAME = "Error, missing username";
    private static final String ERRMSG_MISSING_POST_ID = "Error, missing post id";
    private static final String ERRMSG_POST_ID_NOT_NUMBER = "Error, post id is not a number";
    private static final String ERRMSG_USER_EXISTS = "Error, user already exists";
    private static final String ERRMSG_TOO_MANY_USERS = "Error, too many users";
    private static final String ERRMSG_TOO_MANY_POSTS = "Error, too many posts";
    private static final String ERRMSG_TOO_MANY_ARGS = "Error, too many arguments";
    private static final String ERRMSG_INVALID_USERNAME = "Error, invalid username";
    private static final String ERRMSG_INVALID_POST_TEXT = "Error, invalid post text";
    private static final String ERRMSG_USER_UNKNOWN = "Error, user unknown";
    private static final String ERRMSG_POST_UNKNOWN = "Error, unknown post";
    private static final String ERRMSG_COMMAND_UNKNOWN = "Error, unknown command";
    private static final String ERRMSG_MISSING_USERNAME_OR_POST_TEXT = "Error, missing username or post text";

    private static final String COMMAND_FSTR_PREFIX_ADD_USER = "add-user %s ";
    private static final String COMMAND_FSTR_PREFIX_POST = "post %s ";

    private static final String REGEX_NUMBER = "^[0-9]+$";

    private static final String COMMAND_ADD_USER = "add-user";
    private static final String COMMAND_SHOW_USER = "show-user";
    private static final String COMMAND_POST = "post";
    private static final String COMMAND_LIST_POSTS = "list-posts";
    private static final String COMMAND_SHOW_POST = "show-post";
    private static final String COMMAND_DELETE_POST = "delete-post";
    private static final String COMMAND_QUIT = "quit";

    private static final int NETWORK_USER_CAPACITY = 5;
    private static final int NETWORK_POST_CAPACITY = 10;

    private Network network = null;

    private KITogram(int networkUserCapacity, int networkPostCapacity) {
        this.network = new Network(networkUserCapacity, networkPostCapacity);
    }

    private static void handleCmdAddUser(KITogram kitogram, String cmdStr, String[] cmdSpilt) {
        if (cmdSpilt.length <= 1) {
            IO.println(ERRMSG_MISSING_USERNAME);
            return;
        }

        String username = cmdSpilt[1];
        String displayName = (cmdSpilt.length > 2) ? cmdStr.replaceFirst(COMMAND_FSTR_PREFIX_ADD_USER.formatted(username), "") : username;
        
        if (kitogram.network.findUser(username) != null) {
            IO.println(ERRMSG_USER_EXISTS);
            return;
        }

        if (kitogram.network.isUserStorageFull()) {
            IO.println(ERRMSG_TOO_MANY_USERS);
            return;
        }

        if (!User.isValidUsername(username)) {
            IO.println(ERRMSG_INVALID_USERNAME);
            return;
        }

        User newUser = new User(username, displayName, AccountType.PUBLIC);
        kitogram.network.addUser(newUser);
        IO.println(MSG_OK);
    }

    private static void handleCmdShowUser(KITogram kitogram, String[] cmdSpilt) {
        if (cmdSpilt.length > 2) {
            IO.println(ERRMSG_TOO_MANY_ARGS);
            return;
        }

        if (cmdSpilt.length <= 1) {
            IO.println(ERRMSG_MISSING_USERNAME);
            return;
        }

        String username = cmdSpilt[1];
        User user = kitogram.network.findUser(username);
        if (user == null) {
            IO.println(ERRMSG_USER_UNKNOWN);
            return;
        }

        IO.println(user.showProfile());
    }

    private static void handleCmdPost(KITogram kitogram, String cmdStr, String[] cmdSpilt) {
        if (cmdSpilt.length <= 2) {
            IO.println(ERRMSG_MISSING_USERNAME_OR_POST_TEXT);
            return;
        }
        if (kitogram.network.isPostStorageFull()) {
            IO.println(ERRMSG_TOO_MANY_POSTS);
            return;
        }

        String username = cmdSpilt[1];
        User postAuthor = kitogram.network.findUser(username);
        if (postAuthor == null) {
            IO.println(ERRMSG_USER_UNKNOWN);
            return;
        }

        String postText = cmdStr.replaceFirst(COMMAND_FSTR_PREFIX_POST.formatted(username), "");
        if (!Post.isValidText(postText)) {
            IO.println(ERRMSG_INVALID_POST_TEXT);
            return;
        }
        
        Post newPost = kitogram.network.addPost(postAuthor, postText); // shouldn't be null
        IO.println(newPost.render());
    }

    private static void handleCmdListPosts(KITogram kitogram, String[] cmdSpilt) {
        if (cmdSpilt.length > 2) {
            IO.println(ERRMSG_TOO_MANY_ARGS);
            return;
        }

        if (cmdSpilt.length <= 1) {
            IO.println(ERRMSG_MISSING_USERNAME);
            return;
        }

        String username = cmdSpilt[1];
        User user = kitogram.network.findUser(username);
        if (user == null) {
            IO.println(ERRMSG_USER_UNKNOWN);
            return;
        }
        
        Post[] postsOfUserList = kitogram.network.postsOf(user); // can be empty but shouldn't be null
        for (var post : postsOfUserList) {
            IO.println(post.render());
        }
    }

    private static void handleCmdShowPost(KITogram kitogram, String[] cmdSpilt) {
        if (cmdSpilt.length > 2) {
            IO.println(ERRMSG_TOO_MANY_ARGS);
            return;
        }

        if (cmdSpilt.length <= 1) {
            IO.println(ERRMSG_MISSING_POST_ID);
            return;
        }

        String postIdStr = cmdSpilt[1];
        if (!postIdStr.matches(REGEX_NUMBER)) {
            IO.println(ERRMSG_POST_ID_NOT_NUMBER);
            return;
        }
        int postId = Integer.parseInt(postIdStr);

        Post post = kitogram.network.findPost(postId);
        if (post == null) {
            IO.println(ERRMSG_POST_UNKNOWN);
            return;
        }

        IO.println(post.render());
    }

    private static void handleCmdDeletePost(KITogram kitogram, String[] cmdSpilt) {
        if (cmdSpilt.length > 2) {
            IO.println(ERRMSG_TOO_MANY_ARGS);
            return;
        }

        if (cmdSpilt.length <= 1) {
            IO.println(ERRMSG_MISSING_POST_ID);
            return;
        }

        String postIdStr = cmdSpilt[1];
        if (!postIdStr.matches(REGEX_NUMBER)) {
            IO.println(ERRMSG_POST_ID_NOT_NUMBER);
            return;
        }
        int postId = Integer.parseInt(postIdStr);

        if (!kitogram.network.deletePost(postId)) {
            IO.println(ERRMSG_POST_UNKNOWN);
            return;
        }

        IO.println(MSG_OK);
    }

    public static void main(String[] args) {
        KITogram kitogram = new KITogram(NETWORK_USER_CAPACITY, NETWORK_POST_CAPACITY);

        while (true) {
            String input = IO.readln();

            if (input == null || input.isBlank()) {
                continue;
            }
            input = input.strip();

            String[] split = input.split(" ");
            String cmd = split[0];

            switch (cmd) {
                case COMMAND_ADD_USER:
                    handleCmdAddUser(kitogram, input, split);             
                    break;

                case COMMAND_SHOW_USER:
                    handleCmdShowUser(kitogram, split);
                    break;

                case COMMAND_POST:
                    handleCmdPost(kitogram, input, split);
                    break;

                case COMMAND_LIST_POSTS:
                    handleCmdListPosts(kitogram, split);
                    break;

                case COMMAND_SHOW_POST:
                    handleCmdShowPost(kitogram, split);
                    break;

                case COMMAND_DELETE_POST:
                    handleCmdDeletePost(kitogram, split);
                    break;

                case COMMAND_QUIT:
                    return;
            
                default:
                    IO.println(ERRMSG_COMMAND_UNKNOWN);
                    break;
            }
        }
    }
}
