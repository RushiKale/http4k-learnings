#!/usr/bin/env python3

import os, argparse


def all_source_file_paths():
    repo_root_dir = os.path.dirname(os.path.realpath(__file__))
    for root, dirs, files in os.walk(repo_root_dir):
        path_parts = os.path.normpath(root).split(os.sep)
        if ".git" in path_parts or '.gradle' in path_parts or '.idea' in path_parts:
            continue
        for filename in files:
            yield os.path.join(root, filename)


def replace_in_file(file_path, old, new):
    with open(file_path, "r") as f:
        before = f.read()
    with open(file_path, "w") as f:
        f.write(before.replace(old, new))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(
        prog='Template project initializer',
        description='Search and replaces things needed to configure this for your team')
    parser.add_argument('-t', '--teamName', required=True)
    parser.add_argument('-s', '--slackChannel', help="Slack channel for build notifications", required=True)
    args = parser.parse_args()
    slack_channel = args.slackChannel.replace("#", "")
    if slack_channel != args.slackChannel:
        print('Info - "#" not needed in slack channel name argument, so all "#" characters have been removed')

    for file_path in all_source_file_paths():
        if os.path.split(file_path)[1].startswith('.halfpipe.io'):
            replace_in_file(file_path, 'slack_channel: "#http4k-sn-template-automated-messages"', f'slack_channel: "#{slack_channel}"')
            replace_in_file(file_path, "SLACK_CHANNEL: http4k-sn-template-automated-messages", f"SLACK_CHANNEL: {slack_channel}")
            replace_in_file(file_path, "http4k-sn", args.teamName)
