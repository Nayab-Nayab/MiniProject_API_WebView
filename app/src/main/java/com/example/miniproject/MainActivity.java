package com.example.miniproject;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvPosts;
    PostAdapter adapter;
    DBHelper dbHelper;
    ArrayList<Post> postList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rvPosts = findViewById(R.id.rvPosts);
        rvPosts.setLayoutManager(new LinearLayoutManager(this));

        dbHelper = new DBHelper(this);
        postList = dbHelper.getPosts();

        adapter = new PostAdapter(this, postList);
        rvPosts.setAdapter(adapter);

        // Fetch posts from API
        new FetchPostsTask(this).execute();

        Button btnOpenWebView = findViewById(R.id.btnOpenWebView);
        btnOpenWebView.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, WebViewActivity.class);
            startActivity(intent);
        });
    }
}