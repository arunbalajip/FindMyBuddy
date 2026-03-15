package net.frygo.findmybuddy;

import java.util.ArrayList;
import java.util.List;

import com.bumptech.glide.Glide;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

public class NewsRowAdapter extends ArrayAdapter<Item> implements Filterable {

    private Activity activity;
    public List<Item> items;
    private Item objBean;
    private int row;
    BuddyFilter filter;

    public NewsRowAdapter(Activity act, int resource, List<Item> arrayList) {
        super(act, resource, arrayList);
        this.activity = act;
        this.row = resource;
        this.items = arrayList;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        View view = convertView;
        ViewHolder holder;
        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) activity
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(row, null);
            holder = new ViewHolder();
            view.setTag(holder);
        } else {
            holder = (ViewHolder) view.getTag();
        }

        if ((items == null) || ((position + 1) > items.size()))
            return view;

        objBean = items.get(position);

        holder.tvName = (TextView) view.findViewById(R.id.tvname);
        holder.tvEmail = (TextView) view.findViewById(R.id.tvemail);
        holder.imgView = (ImageView) view.findViewById(R.id.image);
        holder.pbar = (ProgressBar) view.findViewById(R.id.pbar);

        if (holder.tvName != null && objBean.getName() != null
                && objBean.getName().trim().length() > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                holder.tvName.setText(Html.fromHtml(objBean.getName(), Html.FROM_HTML_MODE_LEGACY));
            } else {
                holder.tvName.setText(Html.fromHtml(objBean.getName()));
            }
        }
        if (holder.tvEmail != null && objBean.getEmail() != null
                && objBean.getEmail().trim().length() > 0) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                holder.tvEmail.setText(Html.fromHtml(objBean.getEmail(), Html.FROM_HTML_MODE_LEGACY));
            } else {
                holder.tvEmail.setText(Html.fromHtml(objBean.getEmail()));
            }
        }

        if (holder.imgView != null) {
            if (objBean.getLink() != null && objBean.getLink().trim().length() > 0) {
                if (holder.pbar != null) holder.pbar.setVisibility(View.VISIBLE);
                Glide.with(activity)
                        .load(objBean.getLink())
                        .placeholder(R.drawable.profile)
                        .error(R.drawable.profile)
                        .into(holder.imgView);
                if (holder.pbar != null) holder.pbar.setVisibility(View.INVISIBLE);
            } else {
                holder.imgView.setImageResource(R.drawable.profile);
                if (holder.pbar != null) holder.pbar.setVisibility(View.INVISIBLE);
            }
        }

        return view;
    }

    public class ViewHolder {
        public TextView tvName, tvEmail;
        public ImageView imgView;
        public ProgressBar pbar;
    }

    @Override
    public Filter getFilter() {
        if (filter == null) {
            filter = new BuddyFilter();
        }
        return filter;
    }

    private class BuddyFilter extends Filter {

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence prefix, FilterResults results) {
            if (results.count == 0)
                notifyDataSetInvalidated();
            else {
                items = (List<Item>) results.values;
                notifyDataSetChanged();
            }
        }

        @Override
        protected FilterResults performFiltering(CharSequence prefixx) {
            String prefix = prefixx.toString();
            FilterResults results = new FilterResults();
            List<Item> i = new ArrayList<>(items);

            if (prefix != null && prefix.length() > 0) {
                for (int index = 0; index < items.size(); index++) {
                    Item si = items.get(index);
                    if (si.getEmail().contains(prefix)) {
                        i.add(si);
                    }
                }
                results.values = i;
                results.count = i.size();
            } else {
                results.values = items;
                results.count = items.size();
            }
            return results;
        }
    }
}
